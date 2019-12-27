package net.mineaus.modsuite.snapshot.impl;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import java.util.Collection;

public final class EffectSnapshot {
    /* information to snapshot */
    private final Collection<PotionEffect> potionEffectList;

    /**
     * create the object of a snapshot.
     * @param player the player.
     */
    public EffectSnapshot(final Player player){
        this.potionEffectList = player.getActivePotionEffects();
    }

    /**
     * return the snapshot back to the player.
     * @param player the player.
     */
    public void returnSnapshot(final Player player){
        player.getActivePotionEffects().addAll(this.potionEffectList);
    }
}
