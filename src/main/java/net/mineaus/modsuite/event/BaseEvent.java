package net.mineaus.modsuite.event;

import net.mineaus.modsuite.ModSuite;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class BaseEvent extends Event {

    private static final HandlerList handlers = new HandlerList();

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public void call() {
        ModSuite.getInstance().getServer().getPluginManager().callEvent(this);
    }
}
