package poa.packets;

import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemCooldown263 {

    public static Object itemCooldown(org.bukkit.inventory.ItemStack itemStack, int cooldown){
        final ItemStack nmsItem = CraftItemStack.asNMSCopy(itemStack);
        final Item item = nmsItem.getItem();

        final Identifier key = BuiltInRegistries.ITEM.getKey(item);

        return new ClientboundCooldownPacket(key, cooldown);
    }

}
