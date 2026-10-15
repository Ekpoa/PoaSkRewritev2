package poa.packets;

import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.VecDelta;

public class PosRotPacket263 {

    public static Object posPacket(int id, short deltaX, short deltaY, short deltaZ) {
        return new ClientboundMoveEntityPacket.Pos(id, new VecDelta.Linear(deltaX, deltaY, deltaZ), true);
    }

    public static Object rotPacket(int id, int yaw, int pitch) {
        return new ClientboundMoveEntityPacket.Rot(
                id,
                (byte) (yaw * 256.0F / 360.0F),
                (byte) (pitch * 256.0F / 360.0F),
                true
        );
    }
}
