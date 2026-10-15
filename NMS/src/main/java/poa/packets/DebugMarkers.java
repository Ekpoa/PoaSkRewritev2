package poa.packets;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import poa.util.PoaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/** Client-only replacement for the removed coloured debug-marker payload. */
public final class DebugMarkers {

    private static final AtomicInteger NEXT_ID = new AtomicInteger(Integer.MAX_VALUE);
    private static final Map<Integer, Marker> MARKERS = new HashMap<>();

    private DebugMarkers() {
    }

    public static void send(Player player, Location location, String text, Color color, int durationMs) {
        if (!Bukkit.isPrimaryThread()) {
            Location copy = location.clone();
            Bukkit.getScheduler().runTask(PoaPlugin.getPlugin(), () -> send(player, copy, text, color, durationMs));
            return;
        }
        if (!player.isOnline() || !player.getWorld().equals(location.getWorld()) || durationMs <= 0) {
            return;
        }

        int id = NEXT_ID.getAndDecrement();
        Metadata metadata = new Metadata(id);
        metadata.setGravity(false);
        metadata.setBillboard("center");
        metadata.setText(Component.text(text == null || text.isEmpty() ? " " : text));
        metadata.setBackground(color.getAlpha(), color.getRed(), color.getGreen(), color.getBlue());
        metadata.setSeeThrough(true);
        metadata.setWidth(1.0F);
        metadata.setHeight(1.0F);
        metadata.setScale(2.0F, 2.0F, 2.0F);

        Location position = location.clone().add(0.5, 0.5, 0.5);
        SendPacket.sendPacket(player, FakeEntity.fakeEntityPacket(id, position, "text_display", 0));
        SendPacket.sendPacket(player, metadata.build());

        long ticks = Math.max(1L, (durationMs + 49L) / 50L);
        BukkitTask task = Bukkit.getScheduler().runTaskLater(PoaPlugin.getPlugin(), () -> remove(id), ticks);
        MARKERS.put(id, new Marker(player.getUniqueId(), task));
    }

    private static void remove(int id) {
        Marker marker = MARKERS.remove(id);
        if (marker == null) {
            return;
        }
        marker.task().cancel();
        Player player = Bukkit.getPlayer(marker.viewer());
        if (player != null && player.isOnline()) {
            SendPacket.sendPacket(player, FakeEntity.removeFakeEntityPacket(List.of(id)));
        }
    }

    public static void clear(Player player) {
        for (int id : List.copyOf(MARKERS.keySet())) {
            if (MARKERS.get(id).viewer().equals(player.getUniqueId())) {
                remove(id);
            }
        }
    }

    public static void clearAll() {
        for (int id : List.copyOf(MARKERS.keySet())) {
            remove(id);
        }
    }

    private record Marker(UUID viewer, BukkitTask task) {
    }
}
