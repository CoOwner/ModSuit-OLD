package net.mineaus.modsuite.snapshot.impl;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Getter
public final class InventorySnapshot {
    /* item stacks to store*/
    private final ItemStack[] inventory;
    private final ItemStack[] armor;

    /**
     * create the snapshot object.
     * @param player the player.
     */
    public InventorySnapshot(final Player player){
        inventory = player.getInventory().getContents();
        armor = player.getInventory().getArmorContents();
    }

    /**
     * return the snapshot back to the player.
     * @param player the player.
     */
    public void returnSnapshot(final Player player){
        player.getInventory().setContents(this.inventory);
        player.getInventory().setArmorContents(this.armor);
    }
}
