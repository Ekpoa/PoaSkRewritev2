package poa.util;

import org.bukkit.plugin.Plugin;

public class PoaPlugin {

    private static Plugin plugin;

    public static Plugin getPlugin() {
        return plugin;
    }

    public static void setPlugin(Plugin plugin){
        PoaPlugin.plugin = plugin;
         switch (BukkitVersion.getBukkitVersion()){
             case "121" -> PoaPlugin121.setPlugin(plugin);
             case "1211" -> PoaPlugin1211.setPlugin(plugin);
             case "1213" -> PoaPlugin1213.setPlugin(plugin);
            case "1214" -> PoaPlugin1214.setPlugin(plugin);
             case "1215" -> PoaPlugin1215.setPlugin(plugin);
             case "1216" -> PoaPlugin1216.setPlugin(plugin);
             case "1217" -> PoaPlugin1217.setPlugin(plugin);
             case "1218" -> PoaPlugin1218.setPlugin(plugin);
             case "1219" -> PoaPlugin1219.setPlugin(plugin);
             case "12110" -> PoaPlugin12110.setPlugin(plugin);
             case "12111" -> PoaPlugin12111.setPlugin(plugin);
             case "2612" -> PoaPlugin2612.setPlugin(plugin);
             case "262" -> PoaPlugin262.setPlugin(plugin);
             case "263" -> PoaPlugin263.setPlugin(plugin);
        }
    }

}
