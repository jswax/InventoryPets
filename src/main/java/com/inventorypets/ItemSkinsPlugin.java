package com.inventorypets;

import com.inventorypets.commands.SkinCommand;
import com.inventorypets.listeners.SkinListener;
import com.inventorypets.managers.PetDataManager;
import com.inventorypets.managers.SkinManager;
import com.inventorypets.tasks.PetBuffTask;
import org.bukkit.plugin.java.JavaPlugin;

public class ItemSkinsPlugin extends JavaPlugin {
    
    private SkinManager skinManager;
    private PetDataManager petDataManager;
    private PetBuffTask petBuffTask;
    
    @Override
    public void onEnable() {
        saveDefaultConfig();
        
        skinManager = new SkinManager(this);
        petDataManager = new PetDataManager(this);
        
        getCommand("pet").setExecutor(new SkinCommand(this));
        
        getServer().getPluginManager().registerEvents(new SkinListener(this), this);
        
        petBuffTask = new PetBuffTask(this);
        petBuffTask.runTaskTimer(this, 0L, 100L);
        
        getLogger().info("InventoryPets has been enabled!");
    }
    
    @Override
    public void onDisable() {
        if (petBuffTask != null) {
            petBuffTask.cancel();
        }
        getLogger().info("InventoryPets has been disabled!");
    }
    
    public SkinManager getSkinManager() {
        return skinManager;
    }
    
    public PetDataManager getPetDataManager() {
        return petDataManager;
    }
}


