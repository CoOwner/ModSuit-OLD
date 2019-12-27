package net.mineaus.modsuite.snapshot;

import lombok.Getter;
import net.mineaus.modsuite.snapshot.impl.*;
import org.bukkit.entity.Player;

@Getter
public class PlayerSnapshot {
    /* snapshots of information */
    private final InventorySnapshot inventorySnapshot;
    private final GamemodeSnapshot gamemodeSnapshot;
    private final ExpSnapshot expSnapshot;
    private final HungerSnapshot hungerSnapshot;
    private final HealthSnapshot healthSnapshot;
    private final FlightSnapshot flightSnapshot;
    private final EffectSnapshot effectSnapshot;

    /**
     * create the base object of a snapshot.
     * @param player the player.
     */
    public PlayerSnapshot(final Player player){
        this.inventorySnapshot = new InventorySnapshot(player);
        this.gamemodeSnapshot = new GamemodeSnapshot(player);
        this.expSnapshot = new ExpSnapshot(player);
        this.hungerSnapshot = new HungerSnapshot(player);
        this.healthSnapshot = new HealthSnapshot(player);
        this.flightSnapshot = new FlightSnapshot(player);
        this.effectSnapshot = new EffectSnapshot(player);
    }
}
