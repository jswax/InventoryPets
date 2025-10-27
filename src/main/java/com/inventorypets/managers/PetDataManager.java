package com.inventorypets.managers;

import com.inventorypets.ItemSkinsPlugin;
import com.inventorypets.models.PetData;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PetDataManager {
    
    private final ItemSkinsPlugin plugin;
    private final Map<UUID, Map<String, PetData>> playerPets;
    
    public PetDataManager(ItemSkinsPlugin plugin) {
        this.plugin = plugin;
        this.playerPets = new HashMap<>();
    }
    
    public PetData getPetData(Player player, String petId) {
        Map<String, PetData> pets = playerPets.get(player.getUniqueId());
        if (pets == null) {
            pets = new HashMap<>();
            playerPets.put(player.getUniqueId(), pets);
        }
        
        PetData petData = pets.get(petId);
        if (petData == null) {
            petData = new PetData(petId);
            pets.put(petId, petData);
        }
        
        return petData;
    }
    
    public void savePetData(Player player, String petId, PetData petData) {
        Map<String, PetData> pets = playerPets.get(player.getUniqueId());
        if (pets == null) {
            pets = new HashMap<>();
            playerPets.put(player.getUniqueId(), pets);
        }
        pets.put(petId, petData);
    }
    
    public void checkPlayerInventory(Player player) {
        PlayerInventory inventory = player.getInventory();
        Map<String, Integer> petCounts = new HashMap<>();
        
        for (ItemStack item : inventory.getStorageContents()) {
            if (item == null) continue;
            
            if (plugin.getSkinManager().isSkinItem(item)) {
                String petId = plugin.getSkinManager().getSkinId(item);
                if (petId != null) {
                    PetData petData = getPetData(player, petId);
                    petCounts.put(petId, petCounts.getOrDefault(petId, 0) + item.getAmount());
                    
                    petData.addXP(1);
                    savePetData(player, petId, petData);
                }
            }
        }
        
        applyPetBuffs(player, petCounts);
    }
    
    private void applyPetBuffs(Player player, Map<String, Integer> petCounts) {
        for (Map.Entry<String, Integer> entry : petCounts.entrySet()) {
            String petId = entry.getKey();
            int count = entry.getValue();
            PetData petData = getPetData(player, petId);
            
            plugin.getSkinManager().applyPetBuff(player, petId, petData);
        }
    }
}

