package dev.is_a.kre0lidge.infernalmobs.listeners;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.weather.LightningStrikeEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.ItemStack;

import dev.is_a.kre0lidge.infernalmobs.GUI;
import dev.is_a.kre0lidge.infernalmobs.InfernalMobs;
import dev.is_a.kre0lidge.infernalmobs.commands.InfoCommand;
import dev.is_a.kre0lidge.infernalmobs.utils.LootUtils;

public class EventListener implements Listener {
    private final InfernalMobs plugin;
    private HashMap<String, Long> spawnerMap = new HashMap<>();

    public EventListener(InfernalMobs instance) {
        plugin = instance;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        try {
            ItemStack s = plugin.getDiviningStaff();
            if (p.getInventory()
                    .getItemInMainHand()
                    .getItemMeta()
                    .getDisplayName()
                    .equals(s.getItemMeta().getDisplayName())) {
                plugin.getDiviningStaffManager().handlePlayerInteract(e);
            }
        } catch (Exception x) {
        }
    }

    @EventHandler
    public void onEntityBreed(EntityBreedEvent e) {
        if (e.getBreeder() instanceof Player) {
            Player p = (Player) e.getBreeder();
            if (plugin.fertileList.contains(p)) {
                for (int i = 0; i < plugin.rand(1, 4); i++) {
                    LivingEntity babe =
                            (LivingEntity)
                                    e.getEntity()
                                            .getLocation()
                                            .getWorld()
                                            .spawnEntity(
                                                    e.getEntity().getLocation(), e.getEntityType());
                    if (babe instanceof Ageable) ((Ageable) babe).setBaby();
                    if (e.getEntity() instanceof Sheep)
                        ((Sheep) babe).setColor(((Sheep) e.getEntity()).getColor());
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerItemConsumeEvent(PlayerItemConsumeEvent e) {
        Player p = e.getPlayer();
        ItemStack check = e.getItem();

        if (plugin.lootFile.contains("consumeEffects")) {
            ConfigurationSection section =
                    plugin.lootFile.getConfigurationSection("consumeEffects");
            if (section != null) {
                for (String id : section.getKeys(false)) {
                    List<Integer> items = section.getIntegerList(id + ".items");
                    for (int itemID : items) {
                        ItemStack neededItem = plugin.getItem(itemID);
                        if (neededItem != null
                                && neededItem.getItemMeta() != null
                                && check.getItemMeta() != null
                                && check.getItemMeta()
                                        .getDisplayName()
                                        .equals(neededItem.getItemMeta().getDisplayName())
                                && check.getType().equals(neededItem.getType())) {
                            plugin.applyEatEffects(p, Integer.parseInt(id));
                            break;
                        }
                    }
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent e) {
        Player p = e.getPlayer();
        Entity ent = e.getRightClicked();
        if (InfoCommand.getClickStream().contains(p)) {
            InfoCommand.getClickStream().remove(p);

            int infernalIndex = plugin.idSearch(ent.getUniqueId());
            if (infernalIndex == -1) {
                p.sendMessage(LootUtils.hex("&cNot an infernal mob!"));
                return;
            }

            p.sendMessage(LootUtils.hex("&6Infernal Mob Info:"));

            String name = "";
            try {
                name = ent.getCustomName();
            } catch (Exception ignored) {
            }
            p.sendMessage(LootUtils.hex("&eName: &f" + name));
            p.sendMessage(
                    LootUtils.hex(
                            "&eSaved: &f"
                                    + plugin.saveFile.getString(ent.getUniqueId().toString())));
            p.sendMessage(
                    LootUtils.hex(
                            "&eHealth: &f"
                                    + ((LivingEntity) ent)
                                            .getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH)
                                            .getValue()));
            p.sendMessage(LootUtils.hex("&eInfernal Index: &f" + infernalIndex));
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEnitityDamaged(EntityDamageEvent e) {
        Entity mob = e.getEntity();
        if (plugin.idSearch(mob.getUniqueId()) != -1) {
            for (Entity entity : mob.getNearbyEntities(64.0D, 64.0D, 64.0D)) {
                if ((entity instanceof Player)) {
                    GUI.fixBar((Player) entity);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        if (plugin.levitateList.contains(p)) {
            p.setAllowFlight(false);
            plugin.levitateList.remove(p);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onLightningStrike(LightningStrikeEvent e) {
        for (Entity m : e.getLightning().getNearbyEntities(6.0D, 6.0D, 6.0D)) {
            if (plugin.idSearch(m.getUniqueId()) != -1) {
                e.setCancelled(true);
                break;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        World world = event.getPlayer().getWorld();
        plugin.giveMobsPowers(world);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        World world = event.getPlayer().getWorld();
        plugin.giveMobsPowers(world);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onChunkLoad(ChunkLoadEvent e) {
        for (Entity ent : e.getChunk().getEntities()) {
            if (((ent instanceof LivingEntity))
                    && (ent.getCustomName() != null)
                    && (plugin.saveFile.getString(ent.getUniqueId().toString()) != null)) {
                plugin.giveMobPowers(ent);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onChunkUnload(ChunkUnloadEvent e) {
        for (Entity ent : e.getChunk().getEntities()) {
            int s = plugin.idSearch(ent.getUniqueId());
            if (s != -1) {
                plugin.infernalList.remove(plugin.infernalList.get(s));
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityAttack(EntityDamageByEntityEvent event) {
        try {
            Entity attacker = event.getDamager();
            Entity victim = event.getEntity();
            Entity mob;
            if ((attacker instanceof Arrow)) {
                Arrow arrow = (Arrow) event.getDamager();
                if (arrow.getShooter() instanceof Player && !(victim instanceof Player)) {
                    mob = victim;
                    Player player = (Player) arrow.getShooter();
                    plugin.doEffect(player, mob, false);
                } else if (!(arrow.getShooter() instanceof Player) && (victim instanceof Player)) {
                    if (arrow.getShooter() instanceof Entity) {
                        mob = (Entity) arrow.getShooter();
                        Player player = (Player) victim;
                        plugin.doEffect(player, mob, true);
                    }
                }
            } else if ((attacker instanceof Snowball)) {
                Snowball snowBall = (Snowball) event.getDamager();
                if (snowBall.getShooter() != null) {
                    if (snowBall.getShooter() instanceof Player && !(victim instanceof Player)) {
                        mob = victim;
                        Player player = (Player) snowBall.getShooter();
                        plugin.doEffect(player, mob, false);
                    } else if (!(snowBall.getShooter() instanceof Player)
                            && (victim instanceof Player)) {
                        if (snowBall.getShooter() instanceof Entity) {
                            mob = (Entity) snowBall.getShooter();
                            Player player = (Player) victim;
                            plugin.doEffect(player, mob, true);
                        }
                    }
                }
            } else if (((attacker instanceof Player)) && (!(victim instanceof Player))) {
                Player player = (Player) attacker;
                mob = victim;
                plugin.doEffect(player, mob, false);
            } else if ((!(attacker instanceof Player)) && ((victim instanceof Player))) {
                Player player = (Player) victim;
                mob = attacker;
                plugin.doEffect(player, mob, true);
            }
            if (plugin.idSearch(victim.getUniqueId()) != -1) {
                for (Entity entity : victim.getNearbyEntities(64.0D, 64.0D, 64.0D)) {
                    if ((entity instanceof Player)) {
                        GUI.fixBar((Player) entity);
                    }
                }
            }
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, e.getMessage());
            e.printStackTrace();
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onMobSpawn(CreatureSpawnEvent event) {
        World world = event.getEntity().getWorld();
        if ((!event.getEntity().hasMetadata("NPC"))
                && (!event.getEntity().hasMetadata("shopkeeper"))
                && event.getEntity().getCustomName() == null) {
            if (event.getEntity().getType().equals(EntityType.ENDER_DRAGON))
                plugin.getLogger().log(Level.INFO, "Detected Entity Spawn: Ender Dragon");
            if (event.getSpawnReason().equals(CreatureSpawnEvent.SpawnReason.SPAWNER)) {
                Block spawner =
                        plugin.blockNear(event.getEntity().getLocation(), Material.SPAWNER, 10);
                if (spawner != null) {
                    String name = plugin.getLocationName(spawner.getLocation());
                    if (plugin.saveFile.getString("infernalSpawners." + name) != null) {
                        if (this.spawnerMap.get(name) == null) {
                            plugin.makeInfernal(event.getEntity(), true);
                            this.spawnerMap.put(name, plugin.serverTime);
                        } else {
                            long startTime = this.spawnerMap.get(name);
                            long endTime = plugin.serverTime;
                            long timePassed = endTime - startTime;
                            int delay = plugin.saveFile.getInt("infernalSpawners." + name);
                            if (timePassed >= delay) {
                                plugin.makeInfernal(event.getEntity(), true);
                                this.spawnerMap.put(name, plugin.serverTime);
                            } else {
                                event.setCancelled(true);
                            }
                        }
                    }
                }
            }
            if ((event.getEntity().hasMetadata("NPC"))
                    || (event.getEntity().hasMetadata("shopkeeper"))) {
                return;
            }
            String entName = event.getEntity().getType().name();
            if (((plugin.getConfig().getStringList("mobWorlds").contains(world.getName()))
                            || (plugin.getConfig().getStringList("mobWorlds").contains("<all>")))
                    && (plugin.getConfig().getStringList("enabledMobs").contains(entName))
                    && (plugin.getConfig().getInt("naturalSpawnHeight")
                            < event.getEntity().getLocation().getY())
                    && (plugin.getConfig()
                            .getStringList("enabledSpawnReasons")
                            .contains(event.getSpawnReason().toString()))) {
                plugin.makeInfernal(event.getEntity(), false);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockBreak(BlockBreakEvent e) throws IOException {
        if (e.getBlock().getType().equals(Material.SPAWNER)) {
            String name = plugin.getLocationName(e.getBlock().getLocation());
            if (plugin.saveFile.getString("infernalSpawners." + name) != null) {
                plugin.saveFile.set("infernalSpawners." + name, null);
                plugin.saveFile.save(plugin.saveYML);
                if (e.getPlayer().isOp()) {
                    e.getPlayer()
                            .sendMessage(LootUtils.hex("&cYou broke an infernal mob spawner!"));
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDeath(EntityDeathEvent event) {
        try {
            UUID id = event.getEntity().getUniqueId();
            int mobIndex = plugin.idSearch(id);
            if (mobIndex != -1) {
                ArrayList<String> aList;
                if (plugin.findMobAbilities(id) != null) {
                    aList = new ArrayList<>(plugin.findMobAbilities(id));
                } else {
                    return;
                }

                if (aList.contains("explode")) {
                    TNTPrimed tnt =
                            (TNTPrimed)
                                    event.getEntity()
                                            .getWorld()
                                            .spawnEntity(
                                                    event.getEntity().getLocation(),
                                                    EntityType.TNT);
                    tnt.setFuseTicks(1);
                }
                boolean isGhost = false;
                try {
                    if (event.getEntity()
                            .getEquipment()
                            .getHelmet()
                            .getItemMeta()
                            .getDisplayName()
                            .equals(LootUtils.hex("&fGhost Head"))) {
                        isGhost = true;
                    }
                } catch (Exception localException1) {
                }
                if (aList.contains("ghost")) {
                    plugin.spawnGhost(event.getEntity().getLocation());
                }
                Location dropSpot;
                if (aList.contains("molten")) {
                    Location lavaSpot = event.getEntity().getLocation();
                    dropSpot = lavaSpot;
                    dropSpot.setX(dropSpot.getX() - 2.0D);
                } else {
                    dropSpot = event.getEntity().getLocation();
                }
                if ((plugin.getConfig().getBoolean("enableDeathMessages"))
                        && ((event.getEntity().getKiller() instanceof Player))
                        && (!isGhost)) {
                    Player player = event.getEntity().getKiller();
                    if (plugin.getConfig().getList("deathMessages") != null) {
                        List<String> deathMessagesList =
                                plugin.getConfig().getStringList("deathMessages");
                        Random randomGenerator = new Random();
                        int index = randomGenerator.nextInt(deathMessagesList.size());
                        String deathMessage = deathMessagesList.get(index);
                        deathMessage = LootUtils.hex(deathMessage);

                        String mobName = event.getEntity().getType().getName().replace("_", " ");
                        mobName = mobName.substring(0, 1).toUpperCase() + mobName.substring(1);
                        int mobLevel = aList.size();
                        String abilities = plugin.generateString(4, aList);
                        String prefix = plugin.getConfig().getString("namePrefix");
                        if (plugin.getConfig().contains("levelPrefixes." + mobLevel)) {
                            prefix = plugin.getConfig().getString("levelPrefixes." + mobLevel);
                        }
                        prefix = LootUtils.hex(prefix);

                        String weaponName = "fist";
                        if ((player.getInventory().getItemInMainHand() != null)
                                && (!player.getInventory()
                                        .getItemInMainHand()
                                        .getType()
                                        .equals(Material.AIR))) {
                            if (player.getInventory()
                                            .getItemInMainHand()
                                            .getItemMeta()
                                            .getDisplayName()
                                    != null) {
                                weaponName =
                                        player.getInventory()
                                                .getItemInMainHand()
                                                .getItemMeta()
                                                .getDisplayName();
                            } else {
                                weaponName =
                                        player.getInventory()
                                                .getItemInMainHand()
                                                .getType()
                                                .name()
                                                .replace("_", " ")
                                                .toLowerCase();
                            }
                        }

                        deathMessage = deathMessage.replace("<player>", player.getName());
                        deathMessage = deathMessage.replace("<weapon>", weaponName);
                        deathMessage = deathMessage.replace("<mobName>", mobName);
                        deathMessage = deathMessage.replace("<mobLevel>", "" + mobLevel);
                        deathMessage = deathMessage.replace("<abilities>", abilities);
                        deathMessage = deathMessage.replace("<prefix>", prefix);

                        Bukkit.broadcastMessage(deathMessage);
                    } else {
                        plugin.getLogger().warning("No valid death messages found!");
                    }
                }
                if ((plugin.getConfig().getBoolean("enableDrops"))
                        && ((plugin.getConfig().getBoolean("enableFarmingDrops"))
                                || (event.getEntity().getKiller() != null))
                        && ((plugin.getConfig().getBoolean("enableFarmingDrops"))
                                || ((event.getEntity().getKiller() instanceof Player)))) {
                    Player player = null;
                    if ((event.getEntity().getKiller() instanceof Player)) {
                        player = event.getEntity().getKiller();
                    }
                    if ((player != null)
                            && (player.getGameMode().equals(GameMode.CREATIVE))
                            && (plugin.getConfig().getBoolean("noCreativeDrops"))) {
                        return;
                    }
                    ItemStack drop =
                            plugin.getRandomLoot(
                                    player, event.getEntity().getType().getName(), aList.size());
                    if (drop != null) {
                        int min = 1;
                        int max = plugin.getConfig().getInt("dropChance");
                        int randomNum = new Random().nextInt(max - min + 1) + min;
                        if ((dropSpot != null) && (randomNum == 1)) {
                            Item droppedItem =
                                    event.getEntity().getWorld().dropItemNaturally(dropSpot, drop);
                            plugin.keepAlive(droppedItem);
                        }
                        int xpm = plugin.getConfig().getInt("xpMultiplier");
                        int xp = event.getDroppedExp() * xpm;
                        event.setDroppedExp(xp);
                    }
                }
                try {
                    plugin.removeMob(mobIndex);
                } catch (Exception e) {
                    plugin.getLogger().log(Level.WARNING, "Error: ", e);
                }
            }
            return;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "EntityDeathEvent: ", e);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler()
                .runTask(
                        plugin,
                        () -> {
                            plugin.getPotionEffectHandler().checkPlayerPotionEffects(player);
                        });
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityPickupItem(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            Bukkit.getScheduler()
                    .runTask(
                            plugin,
                            () -> {
                                plugin.getPotionEffectHandler().checkPlayerPotionEffects(player);
                            });
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player) {
            Player player = (Player) event.getWhoClicked();
            if (event.getInventory().getType() == InventoryType.PLAYER
                    || event.getInventory().getType() == InventoryType.CRAFTING) {
                Bukkit.getScheduler()
                        .runTask(
                                plugin,
                                () -> {
                                    plugin.getPotionEffectHandler()
                                            .checkPlayerPotionEffects(player);
                                });
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler()
                .runTask(
                        plugin,
                        () -> {
                            plugin.getPotionEffectHandler().checkPlayerPotionEffects(player);
                        });
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerSwapHandItems(PlayerSwapHandItemsEvent event) {
        plugin.getPotionEffectHandler().handleItemSwap(event);
    }
}
