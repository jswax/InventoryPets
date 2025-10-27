package com.inventorypets.models;

import org.bukkit.entity.Player;

public interface PetAbility {
    
    String getName();
    
    String getDescription();
    
    long getCooldown();
    
    void use(Player player, PetData petData);
    
    int getMaxLevel();
    
    double getBuffAmount(PetData petData);
}

