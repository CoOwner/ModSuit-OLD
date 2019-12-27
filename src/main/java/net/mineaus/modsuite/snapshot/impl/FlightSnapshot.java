package net.mineaus.modsuite.snapshot.impl;

import org.bukkit.entity.Player;

public final class FlightSnapshot {
    /* information to snapshot */
    private final boolean allowFlight;
    private final boolean flying;

    /**
     * create the object of a snapshot.
     * @param player the player.
     */
    public FlightSnapshot(final Player player){
        this.allowFlight = player.getAllowFlight();
        this.flying = player.isFlying();
    }

    /**
     * return the snapshot back to the player.
     * @param player the player.
     */
    public void returnSnapshot(final Player player){
        player.setAllowFlight(this.allowFlight);
        player.setFlying(this.flying);
    }
}
