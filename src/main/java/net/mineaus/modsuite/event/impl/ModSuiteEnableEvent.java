package net.mineaus.modsuite.event.impl;

import net.mineaus.modsuite.event.PlayerEvent;
import org.bukkit.entity.Player;

public class ModSuiteEnableEvent extends PlayerEvent {
    public ModSuiteEnableEvent(Player player) {
        super(player);
    }
}
