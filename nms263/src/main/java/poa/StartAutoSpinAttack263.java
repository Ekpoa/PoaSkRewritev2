package poa;

import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.item.ItemStack;
import org.bukkit.Material;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class StartAutoSpinAttack263 {

    public static void startSpinAttack(Player player, int ticks) {
        ((CraftPlayer) player).getHandle().startAutoSpinAttack(ticks, 0, CraftItemStack.asNMSCopy(new org.bukkit.inventory.ItemStack(Material.TRIDENT)));
    }
}
