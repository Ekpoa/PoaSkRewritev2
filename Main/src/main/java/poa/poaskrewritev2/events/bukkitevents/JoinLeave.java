package poa.poaskrewritev2.events.bukkitevents;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import poa.packets.ChangeVision;
import poa.packets.DebugMarkers;
import poa.packets.listener.PacketInjector;
import poa.poaskrewritev2.PoaSkRewritev2;
import poa.poaskrewritev2.hooks.Tab;
import poa.util.BukkitVersion;
import poa.util.GlowMap;

import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public class JoinLeave implements Listener {

    private static final boolean disableTabTeams = PoaSkRewritev2.getINSTANCE().getConfig().getBoolean("DisableTabTeamHandling");

    @EventHandler
    public void connect(PlayerLoginEvent e) {
        switch (BukkitVersion.getBukkitVersion()) {
            case "1202" -> PacketInjector.inject(e, "PoaSk");
        }
    }

    @EventHandler
    public void join(PlayerJoinEvent e) {
        final Player player = e.getPlayer();
        if (disableTabTeams && Bukkit.getPluginManager().isPluginEnabled("TAB")) {
            Bukkit.getScheduler().runTaskLater(PoaSkRewritev2.getINSTANCE(), () -> Tab.removeListener(player), 2L);

        }
        switch (BukkitVersion.getBukkitVersion()) {
            case "1204", "1206", "121", "1211", "1213", "1214", "1215", "1216", "1217", "1218","1219", "12110", "12111", "2612", "262", "263" -> PacketInjector.inject(player, "PoaSk");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player player = e.getPlayer();

        ChangeVision.clear(player);
        DebugMarkers.clear(player);
        PacketInjector.unInject(player);

        Map<Player, List<Integer>> glowMap = GlowMap.getGlowMap();
        if (glowMap == null) {
            PoaSkRewritev2.getINSTANCE().getLogger().log(Level.WARNING, "could not find glow map, its null: " + BukkitVersion.getBukkitVersion());
            return;
        }
        glowMap.remove(player);

        for (List<Integer> targets : glowMap.values()) {
            targets.remove((Integer) player.getEntityId());
        }
    }

}
