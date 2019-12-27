package net.mineaus.modsuite.util;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

public class ItemUtil {
    public static ItemStack setStaffModeItem(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.addItemFlags(ItemFlag.HIDE_DESTROYS);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.addItemFlags(ItemFlag.HIDE_PLACED_ON);
        meta.addItemFlags(ItemFlag.HIDE_POTION_EFFECTS);
        item.setItemMeta(meta);
        return item;
    }

    public static boolean isStaffModeItem(ItemStack itemStack){
        if (itemStack.hasItemMeta()){
            ItemMeta meta = itemStack.getItemMeta();
            if (meta.hasItemFlag(ItemFlag.HIDE_UNBREAKABLE) && meta.hasItemFlag(ItemFlag.HIDE_ENCHANTS) && meta.hasItemFlag(ItemFlag.HIDE_ATTRIBUTES) && meta.hasItemFlag(ItemFlag.HIDE_DESTROYS) && meta.hasItemFlag(ItemFlag.HIDE_PLACED_ON) && meta.hasItemFlag(ItemFlag.HIDE_POTION_EFFECTS)){
                return true;
            }
        }
        return false;
    }

    public static ItemStack createSkull(Player player, String name) {
        ItemStack item = new ItemStack(Material.SKULL_ITEM, 1, (short) 3);
        SkullMeta skullmeta = (SkullMeta) item.getItemMeta();
        skullmeta.setDisplayName(name);
        skullmeta.setOwner(player.getName());
        item.setItemMeta(skullmeta);

        return item;
    }
}
