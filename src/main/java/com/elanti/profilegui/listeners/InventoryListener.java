package com.elanti.profilegui.listeners;

import com.elanti.profilegui.ProfileGuiPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

public class InventoryListener implements Listener {

    private final ProfileGuiPlugin plugin;

    public InventoryListener(ProfileGuiPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        Inventory inventory = event.getInventory();

        if (!isSkinsGuiInventory(inventory)) {
            return;
        }

        event.setCancelled(true);

        plugin.debugLog("Player " + player.getName() + " attempted to interact with ProfileGUI inventory");

        if (event.getClick().isShiftClick()) {
            player.sendMessage(plugin.getMessage("messages.cannot-move-items",
                    "&cYou cannot move items in this GUI!"));
        } else if (event.getClick().isRightClick() || event.getClick().isLeftClick()) {
            player.sendMessage(plugin.getMessage("messages.cannot-take-items",
                    "&cYou cannot take items from this GUI!"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Inventory inventory = event.getInventory();

        if (!isSkinsGuiInventory(inventory)) {
            return;
        }

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();
        plugin.debugLog("Player " + player.getName() + " attempted to drag items in ProfileGUI inventory");

        player.sendMessage(plugin.getMessage("messages.cannot-drag-items",
                "&cYou cannot drag items in this GUI!"));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryMoveItem(InventoryMoveItemEvent event) {
        Inventory source = event.getSource();
        Inventory destination = event.getDestination();

        if (isSkinsGuiInventory(source) || isSkinsGuiInventory(destination)) {
            event.setCancelled(true);
            plugin.debugLog("Attempted to move items involving ProfileGUI inventory - blocked");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryPickupItem(InventoryPickupItemEvent event) {
        Inventory inventory = event.getInventory();

        if (isSkinsGuiInventory(inventory)) {
            event.setCancelled(true);
            plugin.debugLog("Attempted to pickup items from ProfileGUI inventory - blocked");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getPlayer();
        Inventory inventory = event.getInventory();

        if (isSkinsGuiInventory(inventory)) {
            // Detener animaciones cuando se cierra el inventario
            if (plugin.getAnimationManager() != null) {
                plugin.getAnimationManager().stopAnimation(player);
            }
            plugin.debugLog("Player " + player.getName() + " closed ProfileGUI inventory - animations stopped");
        }
    }

    private boolean isSkinsGuiInventory(Inventory inventory) {
        if (inventory == null) {
            return false;
        }

        String title = inventory.getViewers().isEmpty() ? ""
                : inventory.getViewers().get(0).getOpenInventory().title().toString();

        return title.contains("'s Skin") ||
                title.contains("Skin GUI") ||
                title.contains("ProfileGUI") ||
                title.contains("'s Profile") ||
                (inventory.getType() == InventoryType.CHEST &&
                        inventory.getSize() >= 9 &&
                        inventory.getSize() <= 54 &&
                        isSkinsGuiContent(inventory));
    }

    private boolean isSkinsGuiContent(Inventory inventory) {
        int nonEmptySlots = 0;
        int centerSlot = inventory.getSize() / 2;

        for (int i = 0; i < inventory.getSize(); i++) {
            if (inventory.getItem(i) != null) {
                nonEmptySlots++;
            }
        }

        return nonEmptySlots == inventory.getSize() &&
                inventory.getItem(centerSlot) != null;
    }
}
