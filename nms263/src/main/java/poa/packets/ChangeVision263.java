package poa.packets;

import io.papermc.paper.entity.PlayerPostEffects;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import poa.util.PoaPlugin263;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ChangeVision263 {

    private static final Map<UUID, Key> OWNED_EFFECTS = new HashMap<>();

    private ChangeVision263() {
    }


    public static void changeVision(Player player, String entityType) {
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(PoaPlugin263.getPlugin(), () -> changeVision(player, entityType));
            return;
        }
        if (!player.isOnline() || entityType == null) {
            return;
        }

        String effect = switch (entityType.toLowerCase(Locale.ROOT)) {
            case "creeper" -> "creeper";
            case "spider", "cave_spider" -> "spider";
            case "enderman" -> "invert";
            case "player" -> "";
            default -> null;
        };
        if (effect == null) {
            PoaPlugin263.getPlugin().getLogger().warning(
                    "Vision must be creeper, spider, cave_spider, enderman or player."
            );
            return;
        }

        if (effect.isEmpty()) {
            clear(player);
            return;
        }

        UUID playerId = player.getUniqueId();
        Key requested = Key.key("minecraft", effect);
        Key previous = OWNED_EFFECTS.get(playerId);
        PlayerPostEffects postEffects = player.postEffects();

        if (requested.equals(previous)) {
            postEffects.add(requested);
            postEffects.update();
            return;
        }
        if (previous != null) {
            postEffects.remove(previous);
            OWNED_EFFECTS.remove(playerId);
        }

        // An existing effect belongs to its original caller; do not claim it.
        if (postEffects.add(requested)) {
            OWNED_EFFECTS.put(playerId, requested);
        }
        postEffects.update();
    }


    public static void clear(Player player) {
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(PoaPlugin263.getPlugin(), () -> clear(player));
            return;
        }

        Key effect = OWNED_EFFECTS.remove(player.getUniqueId());
        if (effect != null) {
            player.postEffects().remove(effect);
            if (player.isOnline()) {
                player.postEffects().update();
            }
        }
    }


    public static void clearAll() {
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(PoaPlugin263.getPlugin(), ChangeVision263::clearAll);
            return;
        }

        for (UUID playerId : Set.copyOf(OWNED_EFFECTS.keySet())) {
            Player player = Bukkit.getPlayer(playerId);
            if (player == null) {
                OWNED_EFFECTS.remove(playerId);
            } else {
                clear(player);
            }
        }
    }
}
