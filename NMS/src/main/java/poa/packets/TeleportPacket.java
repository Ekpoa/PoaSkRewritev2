package poa.packets;

import poa.util.BukkitVersion;

public class TeleportPacket {

    public static Object packet(int id, double x, double y, double z, float yaw, float pitch, boolean onGround){
        return switch (BukkitVersion.getBukkitVersion()){
            case "1202" -> TeleportPacket1202.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "1204" -> TeleportPacket1204.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "1206" -> TeleportPacket1206.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "121" -> TeleportPacket121.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "1211" -> TeleportPacket1211.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "1213" -> TeleportPacket1213.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "1214" -> TeleportPacket1214.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "1215" -> TeleportPacket1215.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "1216" -> TeleportPacket1216.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "1217" -> TeleportPacket1217.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "1218" -> TeleportPacket1218.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "1219" -> TeleportPacket1219.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "12110" -> TeleportPacket12110.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "12111" -> TeleportPacket12111.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "2612" -> TeleportPacket2612.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "262" -> TeleportPacket262.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            case "263" -> TeleportPacket263.teleportPacket(id, x, y, z, yaw, pitch, onGround);
            default -> null;
        };
    }

}
