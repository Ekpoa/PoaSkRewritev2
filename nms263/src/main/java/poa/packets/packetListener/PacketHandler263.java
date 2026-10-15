package poa.packets.packetListener;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftParticle;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import poa.packets.packetListener.events.*;
import poa.util.Components263;
import poa.util.PoaPlugin263;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class PacketHandler263 extends ChannelDuplexHandler {

    private static final PluginManager PLUGIN_MANAGER = Bukkit.getPluginManager();
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final boolean ALL_PACKETS = PoaPlugin263.getPlugin().getConfig().getBoolean("AllPacketEvent");

    private final Player player;

    public PacketHandler263(Player player) {
        this.player = player;
    }

    @Override
    public void channelRead(ChannelHandlerContext context, Object message) throws Exception {
        Object outgoing = message;
        try {
            if (message instanceof Packet<?> packet) {
                if (ALL_PACKETS) {
                    AllPacketEvent263 event = new AllPacketEvent263(player, true);
                    event.setPacket(packet);
                    event.setClientbound(false);
                    PLUGIN_MANAGER.callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                    packet = replacement(event.getPacket());
                    outgoing = packet;
                }

                if (packet instanceof ServerboundPlayerActionPacket action) {
                    BlockPos position = action.getPos();
                    Location location = new Location(player.getWorld(), position.getX(), position.getY(), position.getZ());
                    PlayerActionEvent263 event = new PlayerActionEvent263(player, true);
                    event.setLocation(location);
                    event.setSequence(action.getSequence());
                    event.setBlock(location.getBlock());
                    event.setAction(action.getAction());
                    event.setActionString(action.getAction().toString());
                    PLUGIN_MANAGER.callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                }
            }
        } catch (Exception exception) {
            log(exception);
        }
        super.channelRead(context, outgoing);
    }

    @Override
    public void write(ChannelHandlerContext context, Object message, ChannelPromise promise) throws Exception {
        Object outgoing = message;
        boolean forwarded = false;
        try {
            if (message instanceof Packet<?> packet) {
                if (ALL_PACKETS && !(packet instanceof ClientboundSystemChatPacket)) {
                    AllPacketEvent263 event = new AllPacketEvent263(player, true);
                    event.setPacket(packet);
                    PLUGIN_MANAGER.callEvent(event);
                    if (event.isCancelled()) {
                        promise.trySuccess();
                        return;
                    }
                    packet = replacement(event.getPacket());
                }

                packet = processOutgoing(packet);
                if (packet == null) {
                    promise.trySuccess();
                    return;
                }
                outgoing = packet;

                if (packet instanceof ClientboundLevelChunkWithLightPacket chunk) {
                    ChunkDataPacketEvent263 event = new ChunkDataPacketEvent263(player, true, chunk.x(), chunk.z());
                    PLUGIN_MANAGER.callEvent(event);
                    if (event.isCancelled()) {
                        promise.trySuccess();
                        return;
                    }

                    forwarded = true;
                    super.write(context, packet, promise);
                    for (ChunkDataPacketEvent263.FakeBlock block : event.getFakeBlocks()) {
                        BlockPos position = new BlockPos(block.x(), block.y(), block.z());
                        ClientboundBlockUpdatePacket update = new ClientboundBlockUpdatePacket(
                                position, ((CraftBlockData) block.blockData()).getState()
                        );
                        super.write(context, update, context.voidPromise());
                    }
                    return;
                }
            }
        } catch (Exception exception) {
            log(exception);
            if (forwarded) {
                return;
            }
        }
        super.write(context, outgoing, promise);
    }

    private Packet<?> processOutgoing(Packet<?> packet) {
        if (packet instanceof ClientboundSetEntityDataPacket metadata) {
            return applyGlow(metadata);
        }
        if (packet instanceof ClientboundLevelParticlesPacket particles) {
            ParticleEvent263 event = new ParticleEvent263(player, true);
            event.setParticle(CraftParticle.minecraftToBukkit(particles.particle().getType()));
            event.setCount(particles.count());
            event.setWorld(player.getWorld());
            event.setX(particles.x());
            event.setY(particles.y());
            event.setZ(particles.z());
            event.setXOffset(particles.xDist());
            event.setYOffset(particles.yDist());
            event.setZOffset(particles.zDist());
            event.setMaxSpeed(particles.xMaxSpeed());
            event.setXMaxSpeed(particles.xMaxSpeed());
            event.setYMaxSpeed(particles.yMaxSpeed());
            event.setZMaxSpeed(particles.zMaxSpeed());
            PLUGIN_MANAGER.callEvent(event);
            return event.isCancelled() ? null : packet;
        }
        if (packet instanceof ClientboundSystemChatPacket chat) {
            SystemChatPacketEvent263 event = new SystemChatPacketEvent263(player, true);
            event.setOverlay(chat.overlay());
            event.setString(MINI_MESSAGE.serialize(Components263.componentActual(chat.content())));
            PLUGIN_MANAGER.callEvent(event);
            return event.isCancelled() ? null : packet;
        }
        if (packet instanceof ClientboundPlayerChatPacket chat) {
            String content = chat.unsignedContent()
                    .map(component -> MINI_MESSAGE.serialize(Components263.componentActual(component)))
                    .orElseGet(() -> chat.body().content());
            PlayerChatPacketEvent263 event = new PlayerChatPacketEvent263(player, true);
            event.setString(content);
            event.setSender(chat.sender());
            PLUGIN_MANAGER.callEvent(event);
            return event.isCancelled() ? null : packet;
        }
        if (packet instanceof ClientboundBlockUpdatePacket update) {
            CraftBlockData data = CraftBlockData.createData(update.getBlockState());
            BlockPos position = update.getPos();
            BlockUpdateEvent263 event = new BlockUpdateEvent263(player, true);
            event.setBlockData(data);
            event.setMaterial(data.getMaterial());
            event.setX(position.getX());
            event.setY(position.getY());
            event.setZ(position.getZ());
            event.setOriginalBlock(event.getLocation().getBlock());
            PLUGIN_MANAGER.callEvent(event);
            if (event.isCancelled()) {
                return null;
            }
            if (event.getBlockData() != null && event.getBlockData() != data) {
                return new ClientboundBlockUpdatePacket(position, ((CraftBlockData) event.getBlockData()).getState());
            }
            return packet;
        }
        if (packet instanceof ClientboundSoundPacket sound) {
            SoundEvent263 event = new SoundEvent263(player, true);
            event.setX(sound.getX());
            event.setY(sound.getY());
            event.setZ(sound.getZ());
            event.setVolume(sound.getVolume());
            event.setPitch(sound.getPitch());
            event.setSeed(sound.getSeed());
            event.setId(sound.getSound().value().location().toString());
            event.setSource(sound.getSource().getName());
            PLUGIN_MANAGER.callEvent(event);
            return event.isCancelled() ? null : packet;
        }
        if (packet instanceof ClientboundSoundEntityPacket sound) {
            SoundEvent263 event = new SoundEvent263(player, true);
            event.setEntity(true);
            event.setVolume(sound.getVolume());
            event.setPitch(sound.getPitch());
            event.setSeed(sound.getSeed());
            event.setId(sound.getSound().value().location().toString());
            event.setSource(sound.getSource().getName());
            PLUGIN_MANAGER.callEvent(event);
            return event.isCancelled() ? null : packet;
        }
        return packet;
    }

    private Packet<?> applyGlow(ClientboundSetEntityDataPacket metadata) {
        List<Integer> targets = GlowMap263.glowMap.get(player);
        if (targets == null || !targets.contains(metadata.id())) {
            return metadata;
        }
        ServerLevel level = ((CraftPlayer) player).getHandle().level();
        Entity entity = level.getEntity(metadata.id());
        if (entity == null || !(entity.getBukkitEntity() instanceof Player target) || target.isGlowing()) {
            return metadata;
        }

        List<SynchedEntityData.DataValue<?>> values = new ArrayList<>(metadata.packedItems());
        boolean changed = false;
        for (int index = 0; index < values.size(); index++) {
            SynchedEntityData.DataValue<?> value = values.get(index);
            if (value.id() == 0 && value.value() instanceof Byte flags) {
                values.set(index, new SynchedEntityData.DataValue<>(0, EntityDataSerializers.BYTE, (byte) (flags | 0x40)));
                changed = true;
            }
        }
        return changed ? new ClientboundSetEntityDataPacket(metadata.id(), values) : metadata;
    }

    private static Packet<?> replacement(Object packet) {
        if (packet instanceof Packet<?> replacement) {
            return replacement;
        }
        throw new IllegalArgumentException("A packet event must contain a Minecraft packet.");
    }

    private static void log(Exception exception) {
        PoaPlugin263.getPlugin().getLogger().log(Level.WARNING, "Could not process a packet", exception);
    }
}
