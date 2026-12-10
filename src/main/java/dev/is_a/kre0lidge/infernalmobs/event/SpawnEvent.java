package dev.is_a.kre0lidge.infernalmobs.event;

import dev.is_a.kre0lidge.infernalmobs.infernal.Mob;

import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class SpawnEvent extends Event implements Cancellable {
    private static final HandlerList handlers = new HandlerList();
    private Entity ent;
    private Mob infernal;
    private boolean cancelled;

    public SpawnEvent(Entity ent, Mob infernal) {
        this.ent = ent;
        this.infernal = infernal;
    }

    public Entity getEntity() {
        return this.ent;
    }

    public Mob getInfernal() {
        return this.infernal;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean b) {
        this.cancelled = b;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
