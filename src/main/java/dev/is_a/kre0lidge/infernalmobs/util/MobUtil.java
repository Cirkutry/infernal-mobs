package dev.is_a.kre0lidge.infernalmobs.util;

import dev.is_a.kre0lidge.infernalmobs.InfernalMobs;
import dev.is_a.kre0lidge.infernalmobs.infernal.Mob;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class MobUtil {

    public static Entity getNearbyBoss(Player p, InfernalMobs plugin) {
        double dis = 26.0D;
        for (Mob m : plugin.infernalList) {
            if (m.entity.getWorld().equals(p.getWorld())) {
                Entity boss = m.entity;
                if (p.getLocation().distance(boss.getLocation()) < dis) {
                    dis = p.getLocation().distance(boss.getLocation());
                    return boss;
                }
            }
        }
        return null;
    }
}
