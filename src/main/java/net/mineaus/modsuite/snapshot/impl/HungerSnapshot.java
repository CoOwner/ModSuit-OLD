package net.mineaus.modsuite.snapshot.impl;

import lombok.Getter;
import org.bukkit.entity.Player;

@Getter
public final class HungerSnapshot {
    /* information to snapshot */
    private final int hunger;
    private final float saturation;

    /**
     * create the snapshot.
     * @param player the player.
     */
    public HungerSnapshot(final Player player){
        this.hunger = player.getFoodLevel();
        this.saturation = player.getSaturation();
    }

    /**
     * return the snapshot back to the player.
     * @param player the player.
     */
    public void returnSnapshot(final Player player){
        player.setFoodLevel(this.hunger);
        player.setSaturation(this.saturation);
    }
}
