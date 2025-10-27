package com.inventorypets.commands;

import com.inventorypets.ItemSkinsPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SkinCommand implements CommandExecutor {
    
    private final ItemSkinsPlugin plugin;
    
    public SkinCommand(ItemSkinsPlugin plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cThis command can only be used by players!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (args.length == 0) {
            sendHelpMessage(player);
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "give":
                if (args.length < 2) {
                    player.sendMessage("§cUsage: /skin give <skin_id>");
                    player.sendMessage("§7Use /skin list to see available skins");
                    return true;
                }
                
                if (!player.hasPermission("inventorypets.use")) {
                    player.sendMessage("§cYou don't have permission to use this command!");
                    return true;
                }
                
                String petId = args[1];
                if (plugin.getSkinManager().getAvailableSkins().contains(petId)) {
                    player.getInventory().addItem(plugin.getSkinManager().createSkinItem(petId));
                    player.sendMessage("§aGave you " + petId + " pet companion!");
                } else {
                    player.sendMessage("§cInvalid pet ID! Use /pet list to see available pets");
                }
                break;
                
            case "list":
                if (!player.hasPermission("inventorypets.use")) {
                    player.sendMessage("§cYou don't have permission to use this command!");
                    return true;
                }
                
                player.sendMessage("§6Available Pets:");
                for (String pet : plugin.getSkinManager().getAvailableSkins()) {
                    player.sendMessage("§7- " + pet);
                }
                break;
                
            case "help":
                sendHelpMessage(player);
                break;
                
            default:
                player.sendMessage("§cUnknown subcommand! Use /skin help for available commands.");
                break;
        }
        
        return true;
    }
    
    private void sendHelpMessage(Player player) {
        player.sendMessage("§6=== Inventory Pets Help ===");
        player.sendMessage("§e/pet give <pet_id> §7- Get a pet companion");
        player.sendMessage("§e/pet list §7- List available pets");
        player.sendMessage("§e/pet help §7- Show this help message");
        player.sendMessage("");
        player.sendMessage("§7How to use:");
        player.sendMessage("§71. Get a pet with /pet give");
        player.sendMessage("§72. Hold the pet in your inventory!");
        player.sendMessage("§73. Get cool buffs while carrying your pet!");
        player.sendMessage("");
        player.sendMessage("§6Available Pets:");
        player.sendMessage("§7🐺 Wolf Pet - +2 Health");
        player.sendMessage("§7🐱 Cat Pet - +1 Health + 0.1 Speed");
        player.sendMessage("§7🦜 Parrot Pet - +0.2 Speed");
        player.sendMessage("§7🐉 Dragon Pet - +3 Health + 1 Damage");
        player.sendMessage("§7🦊 Fox Pet - +0.15 Speed");
        player.sendMessage("§7🐰 Rabbit Pet - +0.25 Speed");
        player.sendMessage("§7🫧 Axolotl Pet - +1.5 Health + 0.1 Speed");
    }
}
