package dev.is_a.kre0lidge.infernalmobs.command.commands;

import dev.is_a.kre0lidge.infernalmobs.InfernalMobs;
import dev.is_a.kre0lidge.infernalmobs.config.LocaleManager;

import java.util.ArrayList;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class InfoCommand extends BaseCommand {

    private static final ArrayList<Player> clickStream = new ArrayList<>();

    public InfoCommand(InfernalMobs plugin, LocaleManager localeManager) {
        super(plugin, localeManager);
    }

    public static ArrayList<Player> getClickStream() {
        return clickStream;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(localeManager.getMessage("commands.player-only"));
            return true;
        }

        Player player = (Player) sender;
        clickStream.add(player);
        sender.sendMessage(localeManager.getMessage("commands.info.instructions"));
        return true;
    }

    @Override
    public String getName() {
        return "info";
    }

    @Override
    public String getUsage() {
        return localeManager.getMessage("commands.info.usage");
    }
}
