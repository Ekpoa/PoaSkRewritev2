package poa.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import poa.util.EntityTypeFromString12111;
import poa.util.PoaPlugin12111;
import poa.util.RefreshPlayer12111;

import java.util.Locale;
import java.util.Set;

public final class ChangeVision12111 {

    private static final Set<String> VISION_TYPES = Set.of("creeper", "spider", "enderman", "cave_spider");

    private ChangeVision12111() {
    }

    public static void changeVision(Player player, String entityType) {
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(PoaPlugin12111.getPlugin(), () -> changeVision(player, entityType));
            return;
        }
        if (!player.isOnline() || entityType == null) {
            return;
        }

        String type = entityType.toLowerCase(Locale.ROOT);
        ServerPlayer handle = ((CraftPlayer) player).getHandle();
        if (type.equals("player")) {
            handle.connection.send(new ClientboundSetCameraPacket(handle));
            return;
        }
        if (!VISION_TYPES.contains(type)) {
            PoaPlugin12111.getPlugin().getLogger().warning(
                    "Vision must be creeper, spider, cave_spider, enderman or player."
            );
            return;
        }

        Entity camera = EntityTypeFromString12111.entityTypeFromString(type)
                .create(handle.level(), EntitySpawnReason.COMMAND);
        if (camera == null) {
            return;
        }
        Location location = player.getLocation();
        camera.setPos(location.getX(), location.getY(), location.getZ());
        handle.connection.send(new ClientboundAddEntityPacket(camera, 0, BlockPos.ZERO));
        handle.connection.send(new ClientboundSetCameraPacket(camera));
        RefreshPlayer12111.refreshPlayer(player);
    }
}
