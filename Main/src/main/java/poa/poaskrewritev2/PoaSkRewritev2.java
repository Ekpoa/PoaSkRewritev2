package poa.poaskrewritev2;

import ch.njol.skript.Skript;
import ch.njol.skript.SkriptAddon;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import poa.guardian.GuardianBeam;
import poa.packets.ChangeVision;
import poa.packets.DebugMarkers;
import poa.packets.listener.PacketInjector;
import poa.poaskrewritev2.effects.entity.EffSetPlayerNameAndSkin;
import poa.poaskrewritev2.events.bukkitevents.JoinLeave;
import poa.poaskrewritev2.events.bukkitevents.KickEvent;
import poa.poaskrewritev2.events.bukkitevents.PlayerLoadEntity;
import poa.poaskrewritev2.expressions.ExprHostname;
import poa.poaskrewritev2.util.ConsoleLogInjector;
import poa.util.BukkitVersion;
import poa.util.PoaPlugin;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;

public final class PoaSkRewritev2 extends JavaPlugin {

    @Getter
    public static PoaSkRewritev2 INSTANCE;

    @Override
    public void onEnable() {
        INSTANCE = this;
        if (!BukkitVersion.isSupported()) {
            getLogger().severe("Unsupported Minecraft version: " + Bukkit.getMinecraftVersion()
                    + ". Supported versions: " + BukkitVersion.supportedVersions());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        saveDefaultConfig();
        FileConfiguration config = getConfig();
        if (!config.isSet("SaveSkinCacheToDisk")) {
            config.set("SaveSkinCacheToDisk", true);
        }
        if (!config.isSet("AllPacketEvent")) {
            config.set("AllPacketEvent", false);
        }
        if (!config.isSet("DisableTabTeamHandling")) {
            config.set("DisableTabTeamHandling", false);
        }
        saveConfig();
        PoaPlugin.setPlugin(this);

        getCommand("poasktest").setExecutor(new TestCommand());
        getCommand("poaskdebug").setExecutor(new DebugCMD());
        SkriptAddon addon = Skript.registerAddon(this);

        PluginManager manager = getServer().getPluginManager();
        manager.registerEvents(new JoinLeave(), this);
        manager.registerEvents(new ExprHostname(), this);
        manager.registerEvents(new EffSetPlayerNameAndSkin(), this);
        manager.registerEvents(new PlayerLoadEntity(), this);
        if (config.getBoolean("PreventSelfInteractionKick")) {
            manager.registerEvents(new KickEvent(), this);
        }

        try {
            addon.loadClasses("poa.poaskrewritev2", "expressions", "effects", "effects.entity",
                    "effects.packets", "effects.fun", "events", "expressions.metadatasec");
        } catch (IOException exception) {
            getLogger().log(Level.SEVERE, "Could not register Skript syntax", exception);
            manager.disablePlugin(this);
            return;
        }

        try {
            ConsoleLogInjector.inject();
        } catch (Exception exception) {
            getLogger().log(Level.WARNING, "Could not register the console log event", exception);
        }

        for (var player : Bukkit.getOnlinePlayers()) {
            PacketInjector.inject(player, "PoaSk");
        }
    }

    @Override
    public void onDisable() {
        ConsoleLogInjector.uninject();
        if (PoaPlugin.getPlugin() != this) {
            return;
        }

        ChangeVision.clearAll();
        DebugMarkers.clearAll();
        for (GuardianBeam beam : List.copyOf(GuardianBeam.dataMap.values())) {
            beam.destroy();
        }
        PacketInjector.unInjectAll();
    }
}
