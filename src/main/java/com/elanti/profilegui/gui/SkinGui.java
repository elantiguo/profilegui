package com.elanti.profilegui.gui;

import com.elanti.profilegui.ProfileGuiPlugin;
import com.elanti.profilegui.utils.MojangSkinFetcher;
import com.elanti.profilegui.utils.SkinsRestorerIntegration;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class SkinGui {

    private final ProfileGuiPlugin plugin;
    private final Player viewer;
    private final Player targetPlayer;
    private Inventory inventory;

    public SkinGui(ProfileGuiPlugin plugin, Player viewer, Player targetPlayer) {
        this.plugin = plugin;
        this.viewer = viewer;
        this.targetPlayer = targetPlayer;

        createInventory();
    }

    private void createInventory() {
        try {
            String title = plugin.getConfig().getString("gui.title", "&6&l%player%'s Skin")
                    .replace("%player%", targetPlayer.getName());
            int size = validateInventorySize(plugin.getConfig().getInt("gui.size", 27));

            Component titleComponent = LegacyComponentSerializer.legacyAmpersand().deserialize(title);
            inventory = Bukkit.createInventory(null, size, titleComponent);

            fillBackground();

            loadSkinAsync();
        } catch (Exception e) {
            plugin.getLogger().severe("Error creating inventory: " + e.getMessage());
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
            return 27;
        return size;
    }

    private void createFallbackInventory() {
        inventory = Bukkit.createInventory(null, 27,
                Component.text("Skin GUI - Error").color(NamedTextColor.RED));
        fillBackground();
        displayError();
    }

    private void fillBackground() {
        try {
            String materialName = plugin.getConfig().getString("gui.background-material", "GRAY_STAINED_GLASS_PANE");
            String backgroundName = plugin.getConfig().getString("gui.background-name", "&7");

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
                    ". Using GRAY_STAINED_GLASS_PANE");
            return Material.GRAY_STAINED_GLASS_PANE;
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
        ItemStack defaultItem = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = defaultItem.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(" ").color(NamedTextColor.GRAY));
            defaultItem.setItemMeta(meta);
        }

        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, defaultItem.clone());
        }
    }

    private void loadSkinAsync() {
        if (!isValidPlayer(targetPlayer)) {
            displayError();
            return;
        }

        CompletableFuture<MojangSkinFetcher.SkinData> skinFuture = trySkinsRestorer()
                .thenCompose(
                        skinData -> skinData != null ? CompletableFuture.completedFuture(skinData) : tryMojangAPI());

        skinFuture.thenAccept(skinData -> {
            if (skinData != null) {
                displaySkin(skinData);
            } else {
                displayError();
            }
        }).exceptionally(throwable -> {
            plugin.getLogger()
                    .warning("Error loading skin for " + targetPlayer.getName() + ": " + throwable.getMessage());
            displayError();
            return null;
        });
    }

    private boolean isValidPlayer(Player player) {
        return player != null && player.isOnline() && !player.getName().trim().isEmpty();
    }

    private CompletableFuture<MojangSkinFetcher.SkinData> trySkinsRestorer() {
        if (!plugin.isSkinsRestorerAvailable()) {
            return CompletableFuture.completedFuture(null);
        }

        SkinsRestorerIntegration skinsRestorer = plugin.getSkinsRestorerIntegration();
        if (skinsRestorer == null) {
            return CompletableFuture.completedFuture(null);
        }

        return skinsRestorer.fetchSkinDataAsync(targetPlayer)
                .exceptionally(throwable -> {
                    plugin.getLogger().warning("SkinsRestorer error: " + throwable.getMessage());
                    return null;
                });
    }

    private CompletableFuture<MojangSkinFetcher.SkinData> tryMojangAPI() {
        plugin.debugLog("Using Mojang API for skin data");

        MojangSkinFetcher mojangFetcher = plugin.getMojangSkinFetcher();
        return mojangFetcher.fetchSkinDataAsync(targetPlayer.getName())
                .exceptionally(throwable -> {
                    plugin.getLogger().warning("Mojang API error: " + throwable.getMessage());
                    return null;
                });
    }

    private void displaySkin(MojangSkinFetcher.SkinData skinData) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                ItemStack skull = createSkinItem();
                if (skull != null) {
                    placeSkinInCenter(skull);
                    sendSuccessMessage();
                    plugin.debugLog("Skin displayed successfully for: " + targetPlayer.getName());
                } else {
                    displayError();
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Error displaying skin: " + e.getMessage());
                displayError();
            }
        });
    }

    private ItemStack createSkinItem() {
        try {
            ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta skullMeta = (SkullMeta) skull.getItemMeta();

            if (skullMeta == null) {
                return null;
            }

            skullMeta.setOwningPlayer(targetPlayer);

            Component title = Component.text(targetPlayer.getName() + "'s Skin")
                    .color(NamedTextColor.GOLD)
                    .decorate(net.kyori.adventure.text.format.TextDecoration.BOLD);

            List<Component> lore = createEnhancedLore();

            skullMeta.displayName(title);
            skullMeta.lore(lore);
            skull.setItemMeta(skullMeta);

            return skull;
        } catch (Exception e) {
            plugin.getLogger().warning("Error creating skin item: " + e.getMessage());
            return null;
        }
    }

    private void placeSkinInCenter(ItemStack skull) {
        int centerSlot = inventory.getSize() / 2;
        inventory.setItem(centerSlot, skull);
    }

    private void sendSuccessMessage() {
        String message = plugin.getMessage("messages.skin-loaded")
                .replace("%player%", targetPlayer.getName());
        viewer.sendMessage(message);
    }

    private void displayError() {
        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                ItemStack errorItem = createErrorItem();
                if (errorItem != null) {
                    placeErrorInCenter(errorItem);
                    sendErrorMessage();
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Error displaying error message: " + e.getMessage());
            }
        });
    }

    private ItemStack createErrorItem() {
        try {
            ItemStack errorItem = new ItemStack(Material.BARRIER);
            ItemMeta meta = errorItem.getItemMeta();

            if (meta == null) {
                return null;
            }

            Component title = Component.text("Error Loading Skin")
                    .color(NamedTextColor.RED);

            List<Component> lore = Arrays.asList(
                    Component.text("Could not load skin for: ").color(NamedTextColor.GRAY)
                            .append(Component.text(targetPlayer.getName()).color(NamedTextColor.WHITE)),
                    Component.text("The player's skin may not be available").color(NamedTextColor.GRAY),
                    Component.text(""),
                    Component.text("Try again later or contact an administrator").color(NamedTextColor.YELLOW));

            meta.displayName(title);
            meta.lore(lore);
            errorItem.setItemMeta(meta);

            return errorItem;
        } catch (Exception e) {
            plugin.getLogger().warning("Error creating error item: " + e.getMessage());
            return null;
        }
    }

    private void placeErrorInCenter(ItemStack errorItem) {
        int centerSlot = inventory.getSize() / 2;
        inventory.setItem(centerSlot, errorItem);
    }

    private void sendErrorMessage() {
        String message = plugin.getMessage("messages.skin-not-available")
                .replace("%player%", targetPlayer.getName());
        viewer.sendMessage(message);
    }

    public void openGui() {
        viewer.openInventory(inventory);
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

    private List<Component> createEnhancedLore() {
        List<Component> lore = new ArrayList<>();

        lore.add(Component.text("═══════════════════════").color(NamedTextColor.DARK_GRAY));
        lore.add(Component.text("Player Information").color(NamedTextColor.YELLOW)
                .decorate(net.kyori.adventure.text.format.TextDecoration.BOLD));
        lore.add(Component.text(""));

        lore.add(Component.text("Name: ").color(NamedTextColor.GRAY)
                .append(Component.text(targetPlayer.getName()).color(NamedTextColor.WHITE)));
        lore.add(Component.text("UUID: ").color(NamedTextColor.GRAY)
                .append(Component.text(targetPlayer.getUniqueId().toString()).color(NamedTextColor.WHITE)));

        lore.add(Component.text("Health: ").color(NamedTextColor.GRAY)
                .append(Component.text(String.format("%.1f", targetPlayer.getHealth())).color(NamedTextColor.RED))
                .append(Component.text("/20").color(NamedTextColor.GRAY)));
        lore.add(Component.text("Food: ").color(NamedTextColor.GRAY)
                .append(Component.text(targetPlayer.getFoodLevel()).color(NamedTextColor.GREEN))
                .append(Component.text("/20").color(NamedTextColor.GRAY)));

        lore.add(Component.text("Level: ").color(NamedTextColor.GRAY)
                .append(Component.text(targetPlayer.getLevel()).color(NamedTextColor.AQUA)));
        lore.add(Component.text("Exp: ").color(NamedTextColor.GRAY)
                .append(Component.text(String.format("%.1f", targetPlayer.getExp() * 100)).color(NamedTextColor.AQUA))
                .append(Component.text("%").color(NamedTextColor.GRAY)));

        lore.add(Component.text(""));
        lore.add(Component.text("═══════════════════════").color(NamedTextColor.DARK_GRAY));
        lore.add(Component.text("Statistics").color(NamedTextColor.YELLOW)
                .decorate(net.kyori.adventure.text.format.TextDecoration.BOLD));
        lore.add(Component.text(""));

        if (plugin.isPlaceholderAPIAvailable()) {
            addPlaceholderStats(lore);
        } else {
            addBasicStats(lore);
        }

        lore.add(Component.text(""));
        lore.add(Component.text("Click to view detailed profile!").color(NamedTextColor.GREEN)
                .decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));

        return lore;
    }

    private void addPlaceholderStats(List<Component> lore) {
        try {
            com.elanti.profilegui.utils.PlaceholderAPIIntegration papiIntegration = plugin
                    .getPlaceholderAPIIntegration();
            if (papiIntegration == null) {
                addBasicStats(lore);
                return;
            }

            String[] placeholders = {
                    "%player_world%", "%player_gamemode%", "%player_ping%",
                    "%statistic_player_kills%", "%statistic_deaths%", "%statistic_mob_kills%",
                    "%vault_eco_balance_formatted%"
            };

            for (String placeholder : placeholders) {
                try {
                    String result = papiIntegration.setPlaceholders(targetPlayer, placeholder);
                    if (result != null && !result.equals(placeholder) && !result.isEmpty()) {
                        String displayName = getPlaceholderDisplayName(placeholder);
                        lore.add(Component.text(displayName + ": ").color(NamedTextColor.GRAY)
                                .append(Component.text(result).color(NamedTextColor.WHITE)));
                    }
                } catch (Exception e) {
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error adding PlaceholderAPI stats: " + e.getMessage());
            addBasicStats(lore);
        }
    }

    private void addBasicStats(List<Component> lore) {
        try {
            int playerKills = targetPlayer.getStatistic(org.bukkit.Statistic.PLAYER_KILLS);
            lore.add(Component.text("Player Kills: ").color(NamedTextColor.GRAY)
                    .append(Component.text(String.valueOf(playerKills)).color(NamedTextColor.WHITE)));

            int deaths = targetPlayer.getStatistic(org.bukkit.Statistic.DEATHS);
            lore.add(Component.text("Deaths: ").color(NamedTextColor.GRAY)
                    .append(Component.text(String.valueOf(deaths)).color(NamedTextColor.WHITE)));

            int mobKills = targetPlayer.getStatistic(org.bukkit.Statistic.MOB_KILLS);
            lore.add(Component.text("Mob Kills: ").color(NamedTextColor.GRAY)
                    .append(Component.text(String.valueOf(mobKills)).color(NamedTextColor.WHITE)));

            lore.add(Component.text("World: ").color(NamedTextColor.GRAY)
                    .append(Component.text(targetPlayer.getWorld().getName()).color(NamedTextColor.WHITE)));

            lore.add(Component.text("Gamemode: ").color(NamedTextColor.GRAY)
                    .append(Component.text(targetPlayer.getGameMode().name()).color(NamedTextColor.WHITE)));
        } catch (Exception e) {
            plugin.getLogger().warning("Error adding basic stats: " + e.getMessage());
        }
    }

    private String getPlaceholderDisplayName(String placeholder) {
        switch (placeholder) {
            case "%player_world%":
                return "World";
            case "%player_gamemode%":
                return "Gamemode";
            case "%player_ping%":
                return "Ping";
            case "%statistic_player_kills%":
                return "Player Kills";
            case "%statistic_deaths%":
                return "Deaths";
            case "%statistic_mob_kills%":
                return "Mob Kills";
            case "%vault_eco_balance_formatted%":
                return "Balance";
            default:
                return placeholder.replace("%", "").replace("_", " ");
        }
    }
}
