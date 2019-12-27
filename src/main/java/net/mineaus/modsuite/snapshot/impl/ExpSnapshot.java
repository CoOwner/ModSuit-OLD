package net.mineaus.modsuite.snapshot.impl;

import lombok.Getter;
import org.bukkit.entity.Player;

@Getter
public final class ExpSnapshot {
    /* information to snapshot */
    private final int level;
    private final float exp;

    /**
     * create a snapshot object.
     * @param player the player.
     */
    public ExpSnapshot(final Player player){
        this.level = player.getLevel();
        this.exp = player.getExp();
    }

    /**
     * return the snapshot back to the player.
     * @param player the player.
     */
    public void returnSnapshot(final Player player){
        player.setLevel(this.level);
        player.setExp(this.exp);
    }
}
