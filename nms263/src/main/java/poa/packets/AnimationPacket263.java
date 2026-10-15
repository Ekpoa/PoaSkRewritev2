package poa.packets;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundSwingAnimationPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;

public class AnimationPacket263 {

    public static Object packet(int id, int animation) {
        if (animation == 0 || animation == 3) {
            InteractionHand hand = animation == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            return new ClientboundSwingAnimationPacket(id, hand, SwingAnimation.DEFAULT);
        }

        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeVarInt(id);
            buffer.writeByte(animation);
            return ClientboundAnimatePacket.STREAM_CODEC.decode(buffer);
        } finally {
            buffer.release();
        }
    }
}
