package com.inventorypets.tasks;

import com.inventorypets.ItemSkinsPlugin;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class PetBuffTask extends BukkitRunnable {
    
    private final ItemSkinsPlugin plugin;
    
    public PetBuffTask(ItemSkinsPlugin plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public void run() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            plugin.getPetDataManager().checkPlayerInventory(player);
        }
    }
}

