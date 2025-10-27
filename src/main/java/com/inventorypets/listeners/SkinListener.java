package com.inventorypets.listeners;

import com.inventorypets.ItemSkinsPlugin;
import com.inventorypets.models.PetData;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class SkinListener implements Listener {
    
    private final ItemSkinsPlugin plugin;
    
    public SkinListener(ItemSkinsPlugin plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getItem() == null) return;
        
        if (!plugin.getSkinManager().isSkinItem(event.getItem())) return;
        
        Player player = event.getPlayer();
        String petId = plugin.getSkinManager().getSkinId(event.getItem());
        
        if (petId == null) return;
        
        PetData petData = plugin.getPetDataManager().getPetData(player, petId);
        
        if (petId.equals("wolf_pet")) {
            if (petData.canUseAbility(5000)) {
                player.setHealth(Math.min(player.getHealth() + 2, player.getMaxHealth()));
                petData.setLastAbilityUse(System.currentTimeMillis());
                plugin.getPetDataManager().savePetData(player, petId, petData);
                player.sendMessage("§a🐺 Your Wolf Pet healed you!");
            } else {
                player.sendMessage("§cYour Wolf Pet is on cooldown!");
            }
        } else if (petId.equals("parrot_pet")) {
            if (petData.canUseAbility(10000)) {
                player.setFoodLevel(Math.min(player.getFoodLevel() + 2, 20));
                petData.setLastAbilityUse(System.currentTimeMillis());
                plugin.getPetDataManager().savePetData(player, petId, petData);
                player.sendMessage("§a🦜 Your Parrot fed you!");
            } else {
                player.sendMessage("§cYour Parrot is on cooldown!");
            }
        } else if (petId.equals("dragon_pet")) {
            if (petData.canUseAbility(60000)) {
                player.setFireTicks(100 * petData.getLevel());
                petData.setLastAbilityUse(System.currentTimeMillis());
                plugin.getPetDataManager().savePetData(player, petId, petData);
                player.sendMessage("§c🐉 Your Dragon breathed fire on nearby enemies!");
            } else {
                player.sendMessage("§cYour Dragon is on cooldown!");
            }
        }
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getWhoClicked();
        ItemStack cursorItem = event.getCursor();
        ItemStack clickedItem = event.getCurrentItem();
        
        if (cursorItem == null || clickedItem == null) {
            return;
        }
        
        if (plugin.getSkinManager().isSkinItem(cursorItem)) {
            if (plugin.getSkinManager().applySkin(player, cursorItem, clickedItem)) {
                event.setCancelled(true);
                cursorItem.setAmount(cursorItem.getAmount() - 1);
                player.setItemOnCursor(cursorItem);
            }
        }
    }
    
    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getWhoClicked();
        ItemStack draggedItem = event.getOldCursor();
        
        if (draggedItem == null || !plugin.getSkinManager().isSkinItem(draggedItem)) {
            return;
        }
        
        for (int slot : event.getRawSlots()) {
            if (slot < event.getView().getTopInventory().getSize()) {
                ItemStack targetItem = event.getView().getItem(slot);
                if (targetItem != null && plugin.getSkinManager().applySkin(player, draggedItem, targetItem)) {
                    event.setCancelled(true);
                    draggedItem.setAmount(draggedItem.getAmount() - 1);
                    player.setItemOnCursor(draggedItem);
                    break;
                }
            }
        }
    }
}


