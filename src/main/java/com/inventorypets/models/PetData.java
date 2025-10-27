package com.inventorypets.models;

import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class PetData {
    
    private final String petId;
    private int level;
    private int xp;
    private long lastAbilityUse;
    
    public PetData(String petId) {
        this.petId = petId;
        this.level = 1;
        this.xp = 0;
        this.lastAbilityUse = 0;
    }
    
    public PetData(String petId, int level, int xp, long lastAbilityUse) {
        this.petId = petId;
        this.level = level;
        this.xp = xp;
        this.lastAbilityUse = lastAbilityUse;
    }
    
    public void addXP(int amount) {
        this.xp += amount;
        
        int xpNeeded = getXPNeededForNextLevel();
        if (xp >= xpNeeded) {
            level++;
            xp = 0;
        }
    }
    
    public int getXPNeededForNextLevel() {
        return (int) (50 * Math.pow(1.2, level - 1));
    }
    
    public boolean canUseAbility(long cooldown) {
        return (System.currentTimeMillis() - lastAbilityUse) >= cooldown;
    }
    
    public void setLastAbilityUse(long time) {
        this.lastAbilityUse = time;
    }
    
    public String getPetId() {
        return petId;
    }
    
    public int getLevel() {
        return level;
    }
    
    public int getXP() {
        return xp;
    }
    
    public long getLastAbilityUse() {
        return lastAbilityUse;
    }
    
    public void saveToContainer(PersistentDataContainer container, NamespacedKey idKey, NamespacedKey levelKey, 
                                NamespacedKey xpKey, NamespacedKey lastUseKey) {
        container.set(idKey, PersistentDataType.STRING, petId);
        container.set(levelKey, PersistentDataType.INTEGER, level);
        container.set(xpKey, PersistentDataType.INTEGER, xp);
        container.set(lastUseKey, PersistentDataType.LONG, lastAbilityUse);
    }
    
    public static PetData loadFromContainer(PersistentDataContainer container, NamespacedKey idKey, NamespacedKey levelKey,
                                            NamespacedKey xpKey, NamespacedKey lastUseKey) {
        if (!container.has(idKey, PersistentDataType.STRING)) {
            return null;
        }
        
        String petId = container.get(idKey, PersistentDataType.STRING);
        int level = container.getOrDefault(levelKey, PersistentDataType.INTEGER, 1);
        int xp = container.getOrDefault(xpKey, PersistentDataType.INTEGER, 0);
        long lastUse = container.getOrDefault(lastUseKey, PersistentDataType.LONG, 0L);
        
        return new PetData(petId, level, xp, lastUse);
    }
}

