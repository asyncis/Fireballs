package com.github.asyncis.fireballs.command;

import com.github.asyncis.fireballs.FireballsPlugin;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class FireballsCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!hasAdminPermission(sender)) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to do that.");
            return true;
        }

        if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
            sender.sendMessage(ChatColor.RED + "Usage: /" + label + " reload");
            return true;
        }

        FireballsPlugin plugin = FireballsPlugin.getInstance();
        plugin.loadConfig();
        sender.sendMessage(ChatColor.GREEN + "Fireballs configuration reloaded.");
        return true;
    }

    static boolean hasAdminPermission(CommandSender sender) {
        return sender.hasPermission("fireballs.admin")
                || sender.hasPermission("FBknockback.admin");
    }
}