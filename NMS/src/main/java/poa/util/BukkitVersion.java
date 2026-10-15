package poa.util;

import org.bukkit.Bukkit;

import java.util.Set;
import java.util.logging.Level;

public final class BukkitVersion {

    private static final Set<String> SUPPORTED = Set.of(
            "1202", "1204", "1206", "121", "1211", "1213", "1214", "1215",
            "1216", "1217", "1218", "1219", "12110", "12111", "2612", "262", "263"
    );

    private static String version;

    private BukkitVersion() {
    }

    public static String getBukkitVersion() {
        if (version == null) {
            version = Bukkit.getMinecraftVersion().replace(".", "");
            if (version.equals("1212")) {
                version = "1213";
            }
            Bukkit.getLogger().log(Level.INFO, "Using version: " + Bukkit.getMinecraftVersion());
        }
        return version;
    }

    public static boolean isSupported() {
        return SUPPORTED.contains(getBukkitVersion());
    }

    public static String supportedVersions() {
        return "1.20.2, 1.20.4, 1.20.6, 1.21 through 1.21.11, 26.1.2, 26.2, 26.3";
    }
}
