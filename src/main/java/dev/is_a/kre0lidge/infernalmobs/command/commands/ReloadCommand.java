package dev.is_a.kre0lidge.infernalmobs.command.commands;

import dev.is_a.kre0lidge.infernalmobs.InfernalMobs;
import dev.is_a.kre0lidge.infernalmobs.config.LocaleManager;
import dev.is_a.kre0lidge.infernalmobs.loot.ConsumeEffectHandler;
import dev.is_a.kre0lidge.infernalmobs.loot.LootManager;
import dev.is_a.kre0lidge.infernalmobs.loot.PotionEffectHandler;

import java.util.logging.Level;

import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

public class ReloadCommand extends BaseCommand {

    public ReloadCommand(InfernalMobs plugin, LocaleManager localeManager) {
        super(plugin, localeManager);
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        try {
            plugin.reloadConfig();
            plugin.getLogger().info("config.yml reloaded successfully.");
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to reload config.yml!", e);
            sender.sendMessage(localeManager.getMessage("commands.reload.failed"));
            return true;
        }

        try {
            plugin.getFileManager().loadLootYML();
            YamlConfiguration lootFile =
                    (YamlConfiguration) plugin.getFileManager().getLootConfig();
            plugin.setLootFile(lootFile);

            LootManager lootManager = new LootManager(plugin, lootFile);
            plugin.setLootManager(lootManager);

            ConsumeEffectHandler consumeEffectHandler = new ConsumeEffectHandler(plugin);
            plugin.setConsumeEffectHandler(consumeEffectHandler);

            PotionEffectHandler potionEffectHandler = new PotionEffectHandler(plugin);
            plugin.setPotionEffectHandler(potionEffectHandler);

            plugin.getLogger().info("loot.yml reloaded successfully.");

            if (plugin.getDiviningStaffManager() != null) {
                plugin.getDiviningStaffManager().removeRecipe();
                plugin.getDiviningStaffManager().addRecipe();
            }
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to reload loot.yml!", e);
            sender.sendMessage(localeManager.getMessage("commands.reload.failed"));
            return true;
        }

        try {
            plugin.getFileManager().loadSaveYML();
            YamlConfiguration saveFile =
                    (YamlConfiguration) plugin.getFileManager().getSaveConfig();
            plugin.setSaveFile(saveFile);

            plugin.getLogger().info("save.yml reloaded successfully.");
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to reload save.yml!", e);
            sender.sendMessage(localeManager.getMessage("commands.reload.failed"));
            return true;
        }

        try {
            localeManager.reload();
            plugin.getLogger().info("Language configuration reloaded successfully.");
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to reload language file!", e);
            sender.sendMessage(localeManager.getMessage("commands.reload.failed"));
            return true;
        }

        sender.sendMessage(localeManager.getMessage("commands.reload.success"));
        return true;
    }

    @Override
    public String getName() {
        return "reload";
    }

    @Override
    public String getUsage() {
        return localeManager.getMessage("commands.reload.usage");
    }
}
