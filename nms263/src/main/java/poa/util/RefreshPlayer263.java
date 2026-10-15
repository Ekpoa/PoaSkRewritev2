package poa.util;

import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.item.ItemCooldowns;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Refreshes the client and restores cooldowns, mounts and nearby player-held leashes. */
public final class RefreshPlayer263 {

    private static final Method REFRESH = refreshMethod();
    private static final Field COOLDOWNS = field(ItemCooldowns.class, "cooldowns");
    private static final Field TICK_COUNT = field(ItemCooldowns.class, "tickCount");
    private static final Field END_TIME = cooldownEndTimeField();

    private RefreshPlayer263() {
    }


    private static Method refreshMethod() {
        try {
            Method method = CraftPlayer.class.getDeclaredMethod("refreshPlayer");
            method.setAccessible(true);
            return method;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Paper's player refresh method is unavailable", exception);
        }
    }


    private static Field field(Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not access cooldown field " + name, exception);
        }
    }


    private static Field cooldownEndTimeField() {
        try {
            Class<?> instance = Class.forName(ItemCooldowns.class.getName() + "$CooldownInstance");
            return field(instance, "endTime");
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("Minecraft's cooldown entry is unavailable", exception);
        }
    }


    public static void refreshPlayer(Player player) {
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(PoaPlugin263.getPlugin(), () -> refreshPlayer(player));
            return;
        }
        if (!player.isOnline()) {
            return;
        }

        ServerPlayer handle = ((CraftPlayer) player).getHandle();
        try {
            // Read before respawning, so a failed snapshot cannot erase client state.
            List<ClientboundCooldownPacket> cooldowns = cooldownPackets(handle.getCooldowns());
            REFRESH.invoke(player);
            restoreConnections(player, handle);
            for (ClientboundCooldownPacket packet : cooldowns) {
                handle.connection.send(packet);
            }
            player.postEffects().update();
        } catch (IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException("Could not refresh " + player.getName(), exception);
        }
    }


    private static List<ClientboundCooldownPacket> cooldownPackets(ItemCooldowns cooldowns)
            throws IllegalAccessException {
        Map<?, ?> entries = (Map<?, ?>) COOLDOWNS.get(cooldowns);
        int currentTick = TICK_COUNT.getInt(cooldowns);
        List<ClientboundCooldownPacket> packets = new ArrayList<>(entries.size());

        for (Map.Entry<?, ?> entry : entries.entrySet()) {
            int remaining = END_TIME.getInt(entry.getValue()) - currentTick;
            if (remaining > 0) {
                packets.add(new ClientboundCooldownPacket((Identifier) entry.getKey(), remaining));
            }
        }
        return packets;
    }


    private static void restoreConnections(Player player, ServerPlayer handle) {
        Entity vehicle = handle.getVehicle();
        if (vehicle != null) {
            handle.connection.send(new ClientboundSetPassengersPacket(vehicle));
        }
        if (!handle.getPassengers().isEmpty()) {
            handle.connection.send(new ClientboundSetPassengersPacket(handle));
        }

        for (org.bukkit.entity.Entity nearby : player.getNearbyEntities(10.0, 10.0, 10.0)) {
            if (nearby instanceof CraftEntity craftEntity
                    && craftEntity.getHandle() instanceof Leashable leashable
                    && leashable.getLeashHolder() == handle) {
                handle.connection.send(new ClientboundSetEntityLinkPacket(craftEntity.getHandle(), handle));
            }
        }
    }
}
