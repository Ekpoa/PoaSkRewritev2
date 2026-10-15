package poa.packets;

import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.phys.Vec3;

public class TeleportPacket263 {

    public static Object teleportPacket(int id, double x, double y, double z, float yaw, float pitch, boolean onGround) {
        return new ClientboundEntityPositionSyncPacket(
                id,
                PositionPath.of(new Vec3(x, y, z)),
                yaw,
                pitch,
                onGround
        );
    }
}
