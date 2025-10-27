package com.inventorypets.managers;

import com.inventorypets.ItemSkinsPlugin;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class SkinManager {
    
    private final ItemSkinsPlugin plugin;
    private final Map<String, SkinData> availableSkins;
    
    public SkinManager(ItemSkinsPlugin plugin) {
        this.plugin = plugin;
        this.availableSkins = new HashMap<>();
        
        loadAvailableSkins();
    }
    
    private void loadAvailableSkins() {
        availableSkins.put("wolf_pet", new SkinData(
            "Wolf Pet",
            "§6🐺 Wolf Pet",
            Arrays.asList("§7An inventory pet companion!", "§7Grants +2 Health"),
            Material.WOLF_SPAWN_EGG,
            EquipmentSlot.HAND,
            Map.of(Attribute.GENERIC_MAX_HEALTH, 2.0)
        ));
        
        availableSkins.put("cat_pet", new SkinData(
            "Cat Pet",
            "§6🐱 Cat Pet",
            Arrays.asList("§7An inventory pet companion!", "§7Grants +1 Health + 0.1 Speed"),
            Material.CAT_SPAWN_EGG,
            EquipmentSlot.HAND,
            Map.of(Attribute.GENERIC_MAX_HEALTH, 1.0, Attribute.GENERIC_MOVEMENT_SPEED, 0.1)
        ));
        
        availableSkins.put("parrot_pet", new SkinData(
            "Parrot Pet",
            "§6🦜 Parrot Pet",
            Arrays.asList("§7An inventory pet companion!", "§7Grants +0.2 Speed"),
            Material.PARROT_SPAWN_EGG,
            EquipmentSlot.HAND,
            Map.of(Attribute.GENERIC_MOVEMENT_SPEED, 0.2)
        ));
        
        availableSkins.put("dragon_pet", new SkinData(
            "Dragon Pet",
            "§c🐉 Dragon Pet",
            Arrays.asList("§7An inventory pet companion!", "§7Grants +3 Health + 1 Damage"),
            Material.ENDER_DRAGON_SPAWN_EGG,
            EquipmentSlot.HAND,
            Map.of(Attribute.GENERIC_MAX_HEALTH, 3.0, Attribute.GENERIC_ATTACK_DAMAGE, 1.0)
        ));
        
        availableSkins.put("fox_pet", new SkinData(
            "Fox Pet",
            "§6🦊 Fox Pet",
            Arrays.asList("§7An inventory pet companion!", "§7Grants +0.15 Speed"),
            Material.FOX_SPAWN_EGG,
            EquipmentSlot.HAND,
            Map.of(Attribute.GENERIC_MOVEMENT_SPEED, 0.15)
        ));
        
        availableSkins.put("rabbit_pet", new SkinData(
            "Rabbit Pet",
            "§6🐰 Rabbit Pet",
            Arrays.asList("§7An inventory pet companion!", "§7Grants +0.25 Speed"),
            Material.RABBIT_SPAWN_EGG,
            EquipmentSlot.HAND,
            Map.of(Attribute.GENERIC_MOVEMENT_SPEED, 0.25)
        ));
        
        availableSkins.put("axolotl_pet", new SkinData(
            "Axolotl Pet",
            "§d🫧 Axolotl Pet",
            Arrays.asList("§7An inventory pet companion!", "§7Grants +1.5 Health + 0.1 Speed"),
            Material.AXOLOTL_SPAWN_EGG,
            EquipmentSlot.HAND,
            Map.of(Attribute.GENERIC_MAX_HEALTH, 1.5, Attribute.GENERIC_MOVEMENT_SPEED, 0.1)
        ));
    }
    
    public ItemStack createSkinItem(String skinId) {
        SkinData skinData = availableSkins.get(skinId);
        if (skinData == null) return null;
        
        ItemStack skinItem = new ItemStack(skinData.material);
        ItemMeta meta = skinItem.getItemMeta();
        
        if (meta == null) return null;
        
        meta.setDisplayName(skinData.displayName);
        
        java.util.List<String> lore = new java.util.ArrayList<>(skinData.lore);
        lore.add("");
        lore.add("§6Level: §e1");
        lore.add("§7XP: §a0 / " + 50);
        
        meta.setLore(lore);
        
        meta.getPersistentDataContainer().set(
            new NamespacedKey(plugin, "skin_item"),
            PersistentDataType.STRING,
            skinId
        );
        
        meta.getPersistentDataContainer().set(
            new NamespacedKey(plugin, "skin_slot"),
            PersistentDataType.STRING,
            skinData.slot.name()
        );
        
        skinItem.setItemMeta(meta);
        return skinItem;
    }
    
    public boolean applySkin(Player player, ItemStack skinItem, ItemStack targetItem) {
        if (!isSkinItem(skinItem)) return false;
        
        String skinId = getSkinId(skinItem);
        SkinData skinData = availableSkins.get(skinId);
        
        if (skinData == null) return false;
        
        if (!isValidTarget(targetItem, skinData.slot)) {
            player.sendMessage("§cThis skin can only be applied to " + getSlotName(skinData.slot) + "!");
            return false;
        }
        
        if (hasSkin(targetItem)) {
            player.sendMessage("§cThis item already has a skin applied!");
            return false;
        }
        
        ItemStack skinnedItem = createSkinnedItem(targetItem, skinData);
        player.getInventory().setItemInMainHand(skinnedItem);
        
        player.sendMessage("§aSuccessfully applied " + skinData.name + " skin!");
        return true;
    }
    
    private ItemStack createSkinnedItem(ItemStack originalItem, SkinData skinData) {
        ItemStack skinnedItem = originalItem.clone();
        ItemMeta meta = skinnedItem.getItemMeta();
        
        if (meta == null) return skinnedItem;
        
        String originalName = originalItem.getItemMeta() != null && originalItem.getItemMeta().getDisplayName() != null 
            ? originalItem.getItemMeta().getDisplayName() 
            : formatItemName(originalItem.getType());
        
        meta.setDisplayName(originalName + " §7(Skinned)");
        
        List<String> lore = new ArrayList<>();
        if (originalItem.getItemMeta() != null && originalItem.getItemMeta().getLore() != null) {
            lore.addAll(originalItem.getItemMeta().getLore());
        }
        lore.add("");
        lore.add("§6═══════════════════");
        lore.add("§6Skin: " + skinData.name);
        lore.add("§6═══════════════════");
        lore.add("§7Applied buffs:");
        
        for (Map.Entry<Attribute, Double> entry : skinData.buffs.entrySet()) {
            String attributeName = formatAttributeName(entry.getKey());
            String color = getBuffColor(entry.getKey());
            lore.add(color + "✦ +" + entry.getValue() + " " + attributeName);
        }
        
        lore.add("");
        lore.add("§8Custom skin applied!");
        
        meta.setLore(lore);
        
        meta.getPersistentDataContainer().set(
            new NamespacedKey(plugin, "applied_skin"),
            PersistentDataType.STRING,
            skinData.name
        );
        
        meta.getPersistentDataContainer().set(
            new NamespacedKey(plugin, "original_item"),
            PersistentDataType.STRING,
            originalItem.getType().name()
        );
        
        skinnedItem.setItemMeta(meta);
        return skinnedItem;
    }
    
    private boolean isValidTarget(ItemStack item, EquipmentSlot slot) {
        if (item == null) return false;
        
        Material type = item.getType();
        
        switch (slot) {
            case HEAD:
                return type.name().contains("HELMET") || type == Material.PLAYER_HEAD;
            case CHEST:
                return type.name().contains("CHESTPLATE");
            case LEGS:
                return type.name().contains("LEGGINGS");
            case FEET:
                return type.name().contains("BOOTS");
            case HAND:
                return type.name().contains("SWORD") || type.name().contains("AXE") || 
                       type.name().contains("PICKAXE") || type.name().contains("SHOVEL") || 
                       type.name().contains("HOE");
            default:
                return false;
        }
    }
    
    private String getSlotName(EquipmentSlot slot) {
        switch (slot) {
            case HEAD: return "helmets";
            case CHEST: return "chestplates";
            case LEGS: return "leggings";
            case FEET: return "boots";
            case HAND: return "tools/weapons";
            default: return "items";
        }
    }
    
    private String formatItemName(Material material) {
        return material.name().toLowerCase().replace("_", " ");
    }
    
    private String formatAttributeName(Attribute attribute) {
        switch (attribute) {
            case GENERIC_MAX_HEALTH: return "Health";
            case GENERIC_ATTACK_DAMAGE: return "Attack Damage";
            case GENERIC_ARMOR_TOUGHNESS: return "Armor Toughness";
            case GENERIC_MOVEMENT_SPEED: return "Movement Speed";
            case GENERIC_ATTACK_SPEED: return "Attack Speed";
            case GENERIC_ARMOR: return "Armor";
            default: return attribute.name();
        }
    }
    
    private String getBuffColor(Attribute attribute) {
        switch (attribute) {
            case GENERIC_MAX_HEALTH: return "§c"; // Red for health
            case GENERIC_ATTACK_DAMAGE: return "§4"; // Dark red for damage
            case GENERIC_ARMOR_TOUGHNESS: return "§7"; // Gray for armor
            case GENERIC_MOVEMENT_SPEED: return "§a"; // Green for speed
            case GENERIC_ATTACK_SPEED: return "§e"; // Yellow for attack speed
            case GENERIC_ARMOR: return "§b"; // Aqua for armor
            default: return "§f"; // White for others
        }
    }
    
    public boolean isSkinItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        
        return item.getItemMeta().getPersistentDataContainer().has(
            new NamespacedKey(plugin, "skin_item"),
            PersistentDataType.STRING
        );
    }
    
    public String getSkinId(ItemStack item) {
        if (!isSkinItem(item)) return null;
        
        return item.getItemMeta().getPersistentDataContainer().get(
            new NamespacedKey(plugin, "skin_item"),
            PersistentDataType.STRING
        );
    }
    
    public boolean hasSkin(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        
        return item.getItemMeta().getPersistentDataContainer().has(
            new NamespacedKey(plugin, "applied_skin"),
            PersistentDataType.STRING
        );
    }
    
    public String getAppliedSkin(ItemStack item) {
        if (!hasSkin(item)) return null;
        
        return item.getItemMeta().getPersistentDataContainer().get(
            new NamespacedKey(plugin, "applied_skin"),
            PersistentDataType.STRING
        );
    }
    
    public Set<String> getAvailableSkins() {
        return availableSkins.keySet();
    }
    
    public SkinData getSkinData(String skinId) {
        return availableSkins.get(skinId);
    }
    
    public void applyPetBuff(org.bukkit.entity.Player player, String petId, com.inventorypets.models.PetData petData) {
        SkinData pet = availableSkins.get(petId);
        if (pet == null) return;
        
        org.bukkit.attribute.AttributeInstance attributeInstance;
        
        for (Map.Entry<org.bukkit.attribute.Attribute, Double> entry : pet.buffs.entrySet()) {
            attributeInstance = player.getAttribute(entry.getKey());
            if (attributeInstance != null) {
                double base = attributeInstance.getBaseValue();
                double bonus = entry.getValue() * petData.getLevel();
                attributeInstance.setBaseValue(base + bonus);
            }
        }
    }
    
    public static class SkinData {
        public final String name;
        public final String displayName;
        public final List<String> lore;
        public final Material material;
        public final EquipmentSlot slot;
        public final Map<Attribute, Double> buffs;
        
        public SkinData(String name, String displayName, List<String> lore, Material material, EquipmentSlot slot, Map<Attribute, Double> buffs) {
            this.name = name;
            this.displayName = displayName;
            this.lore = lore;
            this.material = material;
            this.slot = slot;
            this.buffs = buffs;
        }
    }
}
