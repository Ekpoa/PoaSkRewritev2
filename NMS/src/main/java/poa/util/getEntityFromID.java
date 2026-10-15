package poa.util;

import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;

public class getEntityFromID {

    public static Entity getEntityFromId(int id){
        return switch (BukkitVersion.getBukkitVersion()){
            case "1202" -> EntityFromID1202.getEntityFromId(id);
            case "1204" -> EntityFromID1204.getEntityFromId(id);
            case "1206" -> EntityFromID1206.getEntityFromId(id);
            case "121" -> EntityFromID121.getEntityFromId(id);
            case "1211" -> EntityFromID1211.getEntityFromId(id);
            case "1213" -> EntityFromID1213.getEntityFromId(id);
            case "1214" -> EntityFromID1214.getEntityFromId(id);
            case "1215" -> EntityFromID1215.getEntityFromId(id);
            case "1216" -> EntityFromID1216.getEntityFromId(id);
            case "1217" -> EntityFromID1217.getEntityFromId(id);
            case "1218" -> EntityFromID1218.getEntityFromId(id);
            case "1219" -> EntityFromID1219.getEntityFromId(id);
            case "12110" -> EntityFromID12110.getEntityFromId(id);
            case "12111" -> EntityFromID12111.getEntityFromId(id);
            case "2612" -> EntityFromID2612.getEntityFromId(id);
            case "262" -> EntityFromID262.getEntityFromId(id);
            case "263" -> EntityFromID263.getEntityFromId(id);
            default -> null;
        };
    }

}
