package net.mineaus.modsuite.snapshot.impl;

import lombok.Getter;
import org.bukkit.entity.Player;

@Getter
public final class HealthSnapshot {
    /* the information to snapshot */
    private final double health;

    /**
     * create the object of a snapshot.
     * @param player the player.
     */
    public HealthSnapshot(final Player player){
        this.health = player.getHealth();
    }

    /**
     * return the snapshot back to the player.
     * @param player the player.
     */
    public void returnSnapshot(final Player player){
        player.setHealth(this.health);
    }
}
