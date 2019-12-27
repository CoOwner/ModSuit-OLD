package net.mineaus.modsuite.event.impl;

import net.mineaus.modsuite.event.PlayerEvent;
import org.bukkit.entity.Player;

public class ModSuiteDisableEvent extends PlayerEvent {
    public ModSuiteDisableEvent(Player player) {
        super(player);
    }
}
