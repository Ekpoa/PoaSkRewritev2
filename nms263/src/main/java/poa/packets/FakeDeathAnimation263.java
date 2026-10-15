package poa.packets;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;

public class FakeDeathAnimation263 {

    public static Object packet(int id) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeInt(id);
            buffer.writeByte(3);
            return ClientboundEntityEventPacket.STREAM_CODEC.decode(buffer);
        } finally {
            buffer.release();
        }
    }
}
