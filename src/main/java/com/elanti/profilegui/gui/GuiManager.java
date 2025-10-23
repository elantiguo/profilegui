package com.elanti.profilegui.gui;

import com.elanti.profilegui.ProfileGuiPlugin;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GuiManager {

    private final ProfileGuiPlugin plugin;
    private final Map<UUID, SkinGui> activeGuis;
    private final Map<UUID, Long> guiCreationTimes;

    public GuiManager(ProfileGuiPlugin plugin) {
        this.plugin = plugin;
        this.activeGuis = new HashMap<>();
        this.guiCreationTimes = new HashMap<>();
    }

    public SkinGui createGui(Player viewer, Player targetPlayer) {
        cleanupPlayerGui(viewer);

        SkinGui gui = new SkinGui(plugin, viewer, targetPlayer);

        activeGuis.put(viewer.getUniqueId(), gui);
        guiCreationTimes.put(viewer.getUniqueId(), System.currentTimeMillis());

        plugin.debugLog("Created GUI for " + viewer.getName() + " viewing " + targetPlayer.getName());

        return gui;
    }

    public void openGui(Player viewer, Player targetPlayer) {
        SkinGui gui = createGui(viewer, targetPlayer);
        gui.openGui();
    }

    public boolean hasActiveGui(Player player) {
        return activeGuis.containsKey(player.getUniqueId());
    }

    public SkinGui getActiveGui(Player player) {
        return activeGuis.get(player.getUniqueId());
    }

    public boolean isSkinsGuiInventory(Inventory inventory) {
        if (inventory == null) {
            return false;
        }

        for (SkinGui gui : activeGuis.values()) {
            if (gui.getInventory().equals(inventory)) {
                return true;
            }
        }

        return false;
    }

    public SkinGui getGuiByInventory(Inventory inventory) {
        if (inventory == null) {
            return null;
        }

        for (SkinGui gui : activeGuis.values()) {
            if (gui.getInventory().equals(inventory)) {
                return gui;
            }
        }

        return null;
    }

    public void closePlayerGui(Player player) {
        SkinGui gui = activeGuis.remove(player.getUniqueId());
        guiCreationTimes.remove(player.getUniqueId());

        if (gui != null) {
            plugin.debugLog("Closed GUI for " + player.getName());
        }
    }

    private void cleanupPlayerGui(Player player) {
        if (hasActiveGui(player)) {
            closePlayerGui(player);
        }
    }

    public void cleanupExpiredGuis() {
        long currentTime = System.currentTimeMillis();
        long expirationTime = 30 * 60 * 1000;

        activeGuis.entrySet().removeIf(entry -> {
            UUID playerId = entry.getKey();
            Long creationTime = guiCreationTimes.get(playerId);

            if (creationTime != null && (currentTime - creationTime) > expirationTime) {
                plugin.debugLog("Cleaned up expired GUI for player " + playerId);
                guiCreationTimes.remove(playerId);
                return true;
            }

            return false;
        });
    }

    public void cleanupAllGuis() {
        activeGuis.clear();
        guiCreationTimes.clear();
        plugin.debugLog("Cleaned up all active GUIs");
    }

    public int getActiveGuiCount() {
        return activeGuis.size();
    }

    public boolean isPlayerAuthorized(Player player, Inventory inventory) {
        SkinGui gui = getGuiByInventory(inventory);
        if (gui == null) {
            return false;
        }

        return gui.getViewer().equals(player);
    }
}
