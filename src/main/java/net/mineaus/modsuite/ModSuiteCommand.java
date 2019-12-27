package net.mineaus.modsuite;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ModSuiteCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)){
            return false;
        }
        if (!sender.hasPermission("modsuite.staff")){
            sender.sendMessage(ChatColor.RED + "You do not have permission to execute this command.");
            return false;
        }
        final Player player = (Player) sender;
        final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();
        if (modSuiteManager.getModState(player) == ModSuiteManager.State.DEFAULT) {
            modSuiteManager.enable(player, player.hasPermission("modsuite.admin"));
        } else {
            modSuiteManager.disable(player);
        }
        return false;
    }
}
