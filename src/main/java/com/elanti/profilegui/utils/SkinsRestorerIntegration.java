package com.elanti.profilegui.utils;

import com.elanti.profilegui.ProfileGuiPlugin;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class SkinsRestorerIntegration {

    private final ProfileGuiPlugin plugin;

    public SkinsRestorerIntegration(ProfileGuiPlugin plugin) throws Exception {
        this.plugin = plugin;

        plugin.debugLog("SkinsRestorer integration placeholder initialized");
    }

    public CompletableFuture<MojangSkinFetcher.SkinData> fetchSkinDataAsync(Player player) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                plugin.apiLog("SkinsRestorer integration not yet implemented for player: " + player.getName());

                plugin.debugLog("Falling back to Mojang API for: " + player.getName());
                return null;

            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING,
                        "Error in SkinsRestorer integration for " + player.getName() + ": " + e.getMessage(), e);
                return null;
            }
        });
    }

    public CompletableFuture<Boolean> hasCustomSkinAsync(Player player) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                plugin.apiLog("SkinsRestorer integration not yet implemented for player: " + player.getName());

                return false;

            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING,
                        "Error checking custom skin for " + player.getName() + ": " + e.getMessage(), e);
                return false;
            }
        });
    }
}
