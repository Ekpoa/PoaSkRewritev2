package poa.packets;

import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;

public class PosRotPacket12110 {



    public static Object posPacket(int id, short deltaX, short deltaY, short deltaZ){
        return new ClientboundMoveEntityPacket.Pos(id, deltaX, deltaY, deltaZ, true);
    }


    public static Object rotPacket(int id, int yaw, int pitch){
        return new ClientboundMoveEntityPacket.Rot(id, (byte) (yaw * 256F / 360F), (byte) (pitch * 256F / 360F), true);
    }

}
