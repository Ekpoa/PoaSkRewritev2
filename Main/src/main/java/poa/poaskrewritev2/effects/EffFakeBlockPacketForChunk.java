package poa.poaskrewritev2.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.Event;
import org.jetbrains.annotations.Nullable;
import poa.poaskrewritev2.util.ChunkPacketAccess;
import poa.poaskrewritev2.PoaSkRewritev2;

import java.util.logging.Level;

public class EffFakeBlockPacketForChunk extends Effect {

    static {
        Skript.registerEffect(
                EffFakeBlockPacketForChunk.class,
                "fake block packet at %location% to %blockdata%"
        );
    }

    private Expression<Location> locationExpression;
    private Expression<BlockData> blockDataExpression;

    @SuppressWarnings("unchecked")
    @Override
    public boolean init(Expression<?>[] exprs,
                        int matchedPattern,
                        Kleenean isDelayed,
                        SkriptParser.ParseResult parseResult) {

        locationExpression = (Expression<Location>) exprs[0];
        blockDataExpression = (Expression<BlockData>) exprs[1];
        return true;
    }

    @Override
    protected void execute(Event e) {
        final Location location = locationExpression.getSingle(e);
        final BlockData data = blockDataExpression.getSingle(e);
        if (location == null || data == null) {
            return;
        }

        final ChunkPacketAccess access = ChunkPacketAccess.forEvent(e).orElse(null);
        if (access == null) {
            Skript.error("Fake block packet can only be used inside a chunk data packet event.");
            return;
        }

        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        int chunkX = access.chunkX(e);
        int chunkZ = access.chunkZ(e);

        int coordChunkX = x >> 4;
        int coordChunkZ = z >> 4;

        if (coordChunkX != chunkX || coordChunkZ != chunkZ) {
            PoaSkRewritev2.getINSTANCE().getLogger().log(Level.WARNING,
                    "fake block packet at ("
                            + x + ", " + y + ", " + z + ") is outside of chunk ("
                            + chunkX + ", " + chunkZ + ")"
            );
            return;
        }

        access.addFakeBlock(e, x, y, z, data);
    }

    @Override
    public String toString(@Nullable Event e, boolean debug) {
        return "fake block packet";
    }
}
