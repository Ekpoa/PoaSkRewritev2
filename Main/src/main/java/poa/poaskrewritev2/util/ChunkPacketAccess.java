package poa.poaskrewritev2.util;

import org.bukkit.block.data.BlockData;
import org.bukkit.event.Event;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Optional;

/** Accesses the common chunk-event contract without binding to a single NMS module. */
public final class ChunkPacketAccess {

    private static final ClassValue<Optional<ChunkPacketAccess>> ACCESSORS = new ClassValue<>() {

        @Override
        protected Optional<ChunkPacketAccess> computeValue(Class<?> type) {
            if (!type.getName().startsWith("poa.packets.packetListener.")
                    || !type.getSimpleName().startsWith("ChunkDataPacketEvent")) {
                return Optional.empty();
            }

            try {
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();
                return Optional.of(new ChunkPacketAccess(
                        lookup.findVirtual(type, "getChunkX", MethodType.methodType(int.class)),
                        lookup.findVirtual(type, "getChunkZ", MethodType.methodType(int.class)),
                        lookup.findVirtual(type, "addFakeBlock", MethodType.methodType(
                                void.class, int.class, int.class, int.class, BlockData.class
                        ))
                ));
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Invalid chunk packet event: " + type.getName(), exception);
            }
        }
    };

    private final MethodHandle chunkX;
    private final MethodHandle chunkZ;
    private final MethodHandle addFakeBlock;

    private ChunkPacketAccess(MethodHandle chunkX, MethodHandle chunkZ, MethodHandle addFakeBlock) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.addFakeBlock = addFakeBlock;
    }

    public static Optional<ChunkPacketAccess> forEvent(Event event) {
        return ACCESSORS.get(event.getClass());
    }

    public int chunkX(Event event) {
        try {
            return (int) chunkX.invoke(event);
        } catch (Throwable exception) {
            throw new IllegalStateException("Cannot read chunk X", exception);
        }
    }

    public int chunkZ(Event event) {
        try {
            return (int) chunkZ.invoke(event);
        } catch (Throwable exception) {
            throw new IllegalStateException("Cannot read chunk Z", exception);
        }
    }

    public void addFakeBlock(Event event, int x, int y, int z, BlockData data) {
        try {
            addFakeBlock.invoke(event, x, y, z, data);
        } catch (Throwable exception) {
            throw new IllegalStateException("Cannot add fake block to chunk packet", exception);
        }
    }
}
