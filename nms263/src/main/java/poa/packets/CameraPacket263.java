package poa.packets;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;

public class CameraPacket263 {

    public static Object cameraPacket(int id) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeVarInt(id);
            return ClientboundSetCameraPacket.STREAM_CODEC.decode(buffer);
        } finally {
            buffer.release();
        }
    }
}
