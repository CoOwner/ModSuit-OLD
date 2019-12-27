package net.mineaus.modsuite.snapshot.impl;

import lombok.Getter;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

@Getter
public final class GamemodeSnapshot {
    /* the game mode to snapshot */
    private final GameMode gameMode;

    /**
     * create the snapshot object.
     * @param player the player.
     */
    public GamemodeSnapshot(final Player player){
        this.gameMode = player.getGameMode();
    }

    /**
     * return the snapshot back to the player.
     * @param player the player.
     */
    public void returnSnapshot(final Player player){
        player.setGameMode(this.gameMode);
    }
}
