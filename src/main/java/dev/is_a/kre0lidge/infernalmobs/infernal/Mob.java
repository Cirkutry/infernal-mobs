package dev.is_a.kre0lidge.infernalmobs.infernal;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Entity;

public class Mob {
    private boolean infernal;
    public Entity entity;
    public UUID id;
    public int lives;
    public String effect;
    public List<String> abilityList;

    public Mob(Entity type, UUID i, boolean in, List<String> l, int li, String e) {
        this.entity = type;
        this.id = i;
        this.infernal = in;
        this.abilityList = l;
        this.lives = li;
        this.effect = e;
    }

    public String toString() {
        return "Name: " + this.entity.getType().name() + " Infernal: " + this.infernal + "Abilities:"
                + this.abilityList;
    }

    public void setLives(int i) {
        this.lives = i;
    }
}
