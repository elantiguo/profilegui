package com.elanti.profilegui.gui;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class SlotConfig {
    private String titulo;
    private List<String> lore;
    private Material item;
    private boolean enabled;
    private int slot;

    public SlotConfig(int slot, ConfigurationSection config) {
        this.slot = slot;
        this.titulo = config.getString("titulo", "&c&lUnknown");
        this.lore = config.getStringList("lore");
        this.enabled = config.getBoolean("enabled", true);

        String itemName = config.getString("item", "STONE");
        try {
            this.item = Material.valueOf(itemName.toUpperCase());
        } catch (IllegalArgumentException e) {
            this.item = Material.STONE;
        }
    }

    public String getTitulo() {
        return titulo;
    }

    public List<String> getLore() {
        return lore;
    }

    public Material getItem() {
        return item;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getSlot() {
        return slot;
    }
}

