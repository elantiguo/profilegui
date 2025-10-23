package com.elanti.profilegui.gui;

import com.elanti.profilegui.ProfileGuiPlugin;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PlayerProfileGui {

    private final ProfileGuiPlugin plugin;
    private final Player viewer;
    private final Player targetPlayer;
    private Inventory inventory;

    public PlayerProfileGui(ProfileGuiPlugin plugin, Player viewer, Player targetPlayer) {
        this.plugin = plugin;
        this.viewer = viewer;
        this.targetPlayer = targetPlayer;

        createInventory();
    }

    private void createInventory() {
        try {
            String title = plugin.getConfig().getString("profile-gui.title", "&6&l%player%'s Profile")
                    .replace("%player%", targetPlayer.getName());
            int size = validateInventorySize(plugin.getConfig().getInt("profile-gui.size", 54));

            Component titleComponent = LegacyComponentSerializer.legacyAmpersand().deserialize(title);
            inventory = Bukkit.createInventory(null, size, titleComponent);

            fillBackground();

            addProfileItems();

        } catch (Exception e) {
            plugin.getLogger().severe("Error creating profile inventory: " + e.getMessage());
            e.printStackTrace();
            createFallbackInventory();
        }
    }

    private int validateInventorySize(int size) {
        if (size < 9)
            return 9;
        if (size > 54)
            return 54;
        if (size % 9 != 0)
            return 54;
        return size;
    }

    private void createFallbackInventory() {
        inventory = Bukkit.createInventory(null, 54,
                Component.text("Player Profile - Error").color(NamedTextColor.RED));
        fillBackground();
    }

    private void fillBackground() {
        try {
            String materialName = plugin.getConfig().getString("profile-gui.background-material",
                    "BLACK_STAINED_GLASS_PANE");
            String backgroundName = plugin.getConfig().getString("profile-gui.background-name", "&7");

            Material material = getValidMaterial(materialName);
            ItemStack backgroundItem = createBackgroundItem(material, backgroundName);

            for (int i = 0; i < inventory.getSize(); i++) {
                inventory.setItem(i, backgroundItem.clone());
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error filling background: " + e.getMessage());
            fillDefaultBackground();
        }
    }

    private Material getValidMaterial(String materialName) {
        try {
            return Material.valueOf(materialName.toUpperCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid background material: " + materialName +
                    ". Using BLACK_STAINED_GLASS_PANE");
            return Material.BLACK_STAINED_GLASS_PANE;
        }
    }

    private ItemStack createBackgroundItem(Material material, String displayName) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            Component nameComponent = LegacyComponentSerializer.legacyAmpersand().deserialize(displayName);
            meta.displayName(nameComponent);
            item.setItemMeta(meta);
        }

        return item;
    }

    private void fillDefaultBackground() {
        ItemStack defaultItem = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = defaultItem.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(" ").color(NamedTextColor.GRAY));
            defaultItem.setItemMeta(meta);
        }

        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, defaultItem.clone());
        }
    }

    private void addProfileItems() {
        addConfiguredSlots();
    }

    private void addConfiguredSlots() {
        try {
            ConfigurationSection slotsConfig = plugin.getConfig().getConfigurationSection("profile-gui.slots");
            if (slotsConfig == null) {
                plugin.getLogger().warning("No slots configuration found, using default layout");
                addDefaultSlots();
                return;
            }

            for (String slotKey : slotsConfig.getKeys(false)) {
                try {
                    int slot = Integer.parseInt(slotKey);
                    ConfigurationSection slotConfig = slotsConfig.getConfigurationSection(slotKey);

                    if (slotConfig != null && slotConfig.getBoolean("enabled", true)) {
                        SlotConfig config = new SlotConfig(slot, slotConfig);
                        addConfiguredSlot(config);
                    }
                } catch (NumberFormatException e) {
                    plugin.getLogger().warning("Invalid slot number: " + slotKey);
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error loading configured slots: " + e.getMessage());
            addDefaultSlots();
        }
    }

    private void addConfiguredSlot(SlotConfig config) {
        try {
            ItemStack item = new ItemStack(config.getItem());
            ItemMeta meta = item.getItemMeta();

            if (meta != null) {
                // Manejar específicamente las cabezas de jugador
                if (config.getItem() == Material.PLAYER_HEAD && meta instanceof SkullMeta) {
                    SkullMeta skullMeta = (SkullMeta) meta;
                    skullMeta.setOwningPlayer(targetPlayer);
                    meta = skullMeta;
                }

                // Procesar título con placeholders
                String title = processPlaceholders(config.getTitulo());
                Component titleComponent = LegacyComponentSerializer.legacyAmpersand().deserialize(title);
                meta.displayName(titleComponent);

                // Procesar lore con placeholders
                if (!config.getLore().isEmpty()) {
                    List<Component> loreComponents = new ArrayList<>();
                    for (String loreLine : config.getLore()) {
                        String processedLore = processPlaceholders(loreLine);
                        loreComponents.add(LegacyComponentSerializer.legacyAmpersand().deserialize(processedLore));
                    }
                    meta.lore(loreComponents);
                }

                item.setItemMeta(meta);
                inventory.setItem(config.getSlot(), item);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error creating configured slot " + config.getSlot() + ": " + e.getMessage());
        }
    }

    private String processPlaceholders(String text) {
        if (text == null)
            return "";

        // Reemplazar placeholders básicos
        text = text.replace("%player_name%", targetPlayer.getName());
        text = text.replace("%player_uuid%", targetPlayer.getUniqueId().toString());
        text = text.replace("%player_health%", String.format("%.1f", targetPlayer.getHealth()));
        text = text.replace("%player_food_level%", String.valueOf(targetPlayer.getFoodLevel()));
        text = text.replace("%player_level%", String.valueOf(targetPlayer.getLevel()));
        text = text.replace("%player_exp%", String.format("%.1f", targetPlayer.getExp() * 100));
        text = text.replace("%player_world%", targetPlayer.getWorld().getName());
        text = text.replace("%player_gamemode%", targetPlayer.getGameMode().name());
        text = text.replace("%player_x%", String.format("%.0f", targetPlayer.getLocation().getX()));
        text = text.replace("%player_y%", String.format("%.0f", targetPlayer.getLocation().getY()));
        text = text.replace("%player_z%", String.format("%.0f", targetPlayer.getLocation().getZ()));
        text = text.replace("%player_world_time%", String.valueOf(targetPlayer.getWorld().getTime()));
        text = text.replace("%player_world_weather%", targetPlayer.getWorld().hasStorm() ? "Storm" : "Clear");

        // Estadísticas
        text = text.replace("%statistic_player_kills%",
                String.valueOf(targetPlayer.getStatistic(org.bukkit.Statistic.PLAYER_KILLS)));
        text = text.replace("%statistic_deaths%",
                String.valueOf(targetPlayer.getStatistic(org.bukkit.Statistic.DEATHS)));
        text = text.replace("%statistic_mob_kills%",
                String.valueOf(targetPlayer.getStatistic(org.bukkit.Statistic.MOB_KILLS)));
        text = text.replace("%statistic_animals_bred%",
                String.valueOf(targetPlayer.getStatistic(org.bukkit.Statistic.ANIMALS_BRED)));
        text = text.replace("%statistic_fish_caught%",
                String.valueOf(targetPlayer.getStatistic(org.bukkit.Statistic.FISH_CAUGHT)));
        text = text.replace("%statistic_play_one_minute%", formatTimePlayed());

        // PlaceholderAPI si está disponible
        if (plugin.isPlaceholderAPIAvailable()) {
            try {
                text = PlaceholderAPI.setPlaceholders(targetPlayer, text);
            } catch (Exception e) {
                // Ignorar errores de PlaceholderAPI
            }
        }

        return text;
    }

    private void addDefaultSlots() {
        // Fallback a slots por defecto si no hay configuración
        addBasicInfo();
        addStatistics();
        addEconomyInfo();
        addWorldInfo();
        addTimeInfo();
    }

    private void addBasicInfo() {
        addInfoItem(Material.RED_DYE, "Health",
                String.format("%.1f/20", targetPlayer.getHealth()),
                getSlot("health", 19));

        addInfoItem(Material.BREAD, "Food",
                targetPlayer.getFoodLevel() + "/20",
                getSlot("food", 20));

        addInfoItem(Material.EXPERIENCE_BOTTLE, "Experience",
                "Level " + targetPlayer.getLevel(),
                getSlot("experience", 21));

        addInfoItem(Material.GRASS_BLOCK, "World",
                targetPlayer.getWorld().getName(),
                getSlot("world", 23));

        addInfoItem(Material.DIAMOND_SWORD, "Gamemode",
                targetPlayer.getGameMode().name(),
                getSlot("gamemode", 24));
    }

    private void addStatistics() {
        addStatItem(Material.DIAMOND_SWORD, "Player Kills",
                String.valueOf(targetPlayer.getStatistic(org.bukkit.Statistic.PLAYER_KILLS)),
                getSlot("player-kills", 28));

        addStatItem(Material.SKELETON_SKULL, "Deaths",
                String.valueOf(targetPlayer.getStatistic(org.bukkit.Statistic.DEATHS)),
                getSlot("deaths", 29));

        addStatItem(Material.IRON_SWORD, "Mob Kills",
                String.valueOf(targetPlayer.getStatistic(org.bukkit.Statistic.MOB_KILLS)),
                getSlot("mob-kills", 30));

        addStatItem(Material.WHEAT, "Animals Bred",
                String.valueOf(targetPlayer.getStatistic(org.bukkit.Statistic.ANIMALS_BRED)),
                getSlot("animals-bred", 31));

        addStatItem(Material.FISHING_ROD, "Fish Caught",
                String.valueOf(targetPlayer.getStatistic(org.bukkit.Statistic.FISH_CAUGHT)),
                getSlot("fish-caught", 32));
    }

    private void addEconomyInfo() {
        if (plugin.isPlaceholderAPIAvailable()) {
            try {
                String balance = PlaceholderAPI.setPlaceholders(targetPlayer, "%vault_eco_balance_formatted%");
                if (balance != null && !balance.equals("%vault_eco_balance_formatted%")) {
                    addInfoItem(Material.GOLD_INGOT, "Balance", balance, getSlot("balance", 25));
                }
            } catch (Exception e) {
            }
        }
    }

    private void addWorldInfo() {
        addInfoItem(Material.COMPASS, "Location",
                String.format("%.0f, %.0f, %.0f",
                        targetPlayer.getLocation().getX(),
                        targetPlayer.getLocation().getY(),
                        targetPlayer.getLocation().getZ()),
                getSlot("location", 33));

        addInfoItem(Material.CLOCK, "Time Played",
                formatTimePlayed(), getSlot("time-played", 34));
    }

    private void addTimeInfo() {
        addInfoItem(Material.CLOCK, "Current Time",
                String.valueOf(targetPlayer.getWorld().getTime()), getSlot("current-time", 35));

        addInfoItem(Material.SUNFLOWER, "Weather",
                targetPlayer.getWorld().hasStorm() ? "Storm" : "Clear", getSlot("weather", 36));
    }

    private void addInfoItem(Material material, String name, String value, int slot) {
        try {
            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();

            if (meta == null)
                return;

            Component title = Component.text(name).color(NamedTextColor.YELLOW);
            List<Component> lore = Arrays.asList(
                    Component.text("Value: ").color(NamedTextColor.GRAY)
                            .append(Component.text(value).color(NamedTextColor.WHITE)));

            meta.displayName(title);
            meta.lore(lore);
            item.setItemMeta(meta);

            inventory.setItem(slot, item);
        } catch (Exception e) {
            plugin.getLogger().warning("Error creating info item: " + e.getMessage());
        }
    }

    private void addStatItem(Material material, String name, String value, int slot) {
        try {
            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();

            if (meta == null)
                return;

            Component title = Component.text(name).color(NamedTextColor.AQUA);
            List<Component> lore = Arrays.asList(
                    Component.text("Count: ").color(NamedTextColor.GRAY)
                            .append(Component.text(value).color(NamedTextColor.WHITE)));

            meta.displayName(title);
            meta.lore(lore);
            item.setItemMeta(meta);

            inventory.setItem(slot, item);
        } catch (Exception e) {
            plugin.getLogger().warning("Error creating stat item: " + e.getMessage());
        }
    }

    private String formatTimePlayed() {
        try {
            long ticks = targetPlayer.getStatistic(org.bukkit.Statistic.PLAY_ONE_MINUTE);
            long minutes = ticks / 1200;
            long hours = minutes / 60;
            long days = hours / 24;

            if (days > 0) {
                return days + "d " + (hours % 24) + "h " + (minutes % 60) + "m";
            } else if (hours > 0) {
                return hours + "h " + (minutes % 60) + "m";
            } else {
                return minutes + "m";
            }
        } catch (Exception e) {
            return "Unknown";
        }
    }

    public void openGui() {
        viewer.openInventory(inventory);

        // Iniciar animaciones si están habilitadas
        if (plugin.getAnimationManager() != null && plugin.getAnimationManager().isAnimationsEnabled()) {
            plugin.getAnimationManager().startAnimation(viewer, inventory);
        }
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Player getViewer() {
        return viewer;
    }

    public Player getTargetPlayer() {
        return targetPlayer;
    }

    public boolean isValid() {
        return viewer != null && viewer.isOnline();
    }

    private int getSlot(String configKey, int defaultSlot) {
        String path = "profile-gui.slots." + configKey;
        String slotString = plugin.getConfig().getString(path, String.valueOf(defaultSlot));

        // Si es un placeholder, procesarlo
        if (slotString.startsWith("%") && slotString.endsWith("%")) {
            String placeholder = slotString.substring(1, slotString.length() - 1);
            int slot = plugin.getConfig().getInt("placeholders." + placeholder, defaultSlot);

            // Validar que el slot esté dentro del rango del inventario
            if (slot < 0 || slot >= inventory.getSize()) {
                plugin.getLogger().warning("Slot inválido para placeholder " + placeholder + ": " + slot
                        + ". Usando slot por defecto: " + defaultSlot);
                return defaultSlot;
            }

            return slot;
        }

        // Si es un número directo
        try {
            int slot = Integer.parseInt(slotString);

            // Validar que el slot esté dentro del rango del inventario
            if (slot < 0 || slot >= inventory.getSize()) {
                plugin.getLogger().warning(
                        "Slot inválido para " + configKey + ": " + slot + ". Usando slot por defecto: " + defaultSlot);
                return defaultSlot;
            }

            return slot;
        } catch (NumberFormatException e) {
            plugin.getLogger().warning("Formato inválido para slot " + configKey + ": " + slotString
                    + ". Usando slot por defecto: " + defaultSlot);
            return defaultSlot;
        }
    }
}
