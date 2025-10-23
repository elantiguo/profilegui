package com.elanti.profilegui;

import com.elanti.profilegui.animation.AnimationManager;
import com.elanti.profilegui.commands.PlayerProfileCommand;
import com.elanti.profilegui.gui.GuiManager;
import com.elanti.profilegui.listeners.InventoryListener;
import com.elanti.profilegui.utils.MojangSkinFetcher;
import com.elanti.profilegui.utils.PlaceholderAPIIntegration;
import com.elanti.profilegui.utils.SkinsRestorerIntegration;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class ProfileGuiPlugin extends JavaPlugin {

    private static ProfileGuiPlugin instance;
    private MojangSkinFetcher mojangSkinFetcher;
    private SkinsRestorerIntegration skinsRestorerIntegration;
    private PlaceholderAPIIntegration placeholderAPIIntegration;
    private boolean skinsRestorerAvailable;
    private boolean placeholderAPIAvailable;
    private GuiManager guiManager;
    private AnimationManager animationManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        initializeSkinFetchers();

        initializePlaceholderAPI();

        initializeGuiManager();

        initializeAnimationManager();

        registerListeners();

        registerCommands();

        startCleanupTask();

        getLogger().info(net.md_5.bungee.api.ChatColor.translateAlternateColorCodes('&',
                getConfig().getString("messages.plugin-enabled", "&aProfileGUI has been enabled successfully!")));

        if (isDebugEnabled()) {
            getLogger().info("Debug mode is enabled");
        }
    }

    @Override
    public void onDisable() {
        if (guiManager != null) {
            guiManager.cleanupAllGuis();
        }

        if (animationManager != null) {
            animationManager.cleanup();
        }

        getLogger().info(net.md_5.bungee.api.ChatColor.translateAlternateColorCodes('&',
                getConfig().getString("messages.plugin-disabled", "&cProfileGUI has been disabled!")));

        instance = null;
    }

    private void initializeSkinFetchers() {
        mojangSkinFetcher = new MojangSkinFetcher(this);

        if (getServer().getPluginManager().getPlugin("SkinsRestorer") != null) {
            try {
                skinsRestorerIntegration = new SkinsRestorerIntegration(this);
                skinsRestorerAvailable = true;
                getLogger().info("SkinsRestorer integration enabled");
            } catch (Exception e) {
                getLogger().warning("Failed to initialize SkinsRestorer integration: " + e.getMessage());
                skinsRestorerAvailable = false;
            }
        } else {
            skinsRestorerAvailable = false;
            getLogger().info("SkinsRestorer not found, using Mojang API as fallback");
        }
    }

    private void initializePlaceholderAPI() {
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            try {
                placeholderAPIIntegration = new PlaceholderAPIIntegration(this);
                placeholderAPIAvailable = true;
                getLogger().info("PlaceholderAPI integration enabled");
            } catch (Exception e) {
                getLogger().warning("Failed to initialize PlaceholderAPI integration: " + e.getMessage());
                placeholderAPIAvailable = false;
            }
        } else {
            placeholderAPIAvailable = false;
            getLogger().info("PlaceholderAPI not found, statistics will be limited");
        }
    }

    private void registerCommands() {
        PlayerProfileCommand profileCommand = new PlayerProfileCommand(this);
        getCommand("playerprofile").setExecutor(profileCommand);
        getCommand("playerprofile").setTabCompleter(profileCommand);
    }

    public MojangSkinFetcher getMojangSkinFetcher() {
        return mojangSkinFetcher;
    }

    public SkinsRestorerIntegration getSkinsRestorerIntegration() {
        return skinsRestorerIntegration;
    }

    public boolean isSkinsRestorerAvailable() {
        return skinsRestorerAvailable;
    }

    public static ProfileGuiPlugin getInstance() {
        return instance;
    }

    public boolean isDebugEnabled() {
        return getConfig().getBoolean("debug.enabled", false);
    }

    public boolean isApiCallLoggingEnabled() {
        return getConfig().getBoolean("debug.log-api-calls", false);
    }

    public void debugLog(String message) {
        if (isDebugEnabled()) {
            getLogger().info("[DEBUG] " + message);
        }
    }

    public void apiLog(String message) {
        if (isApiCallLoggingEnabled()) {
            getLogger().info("[API] " + message);
        }
    }

    public String getMessage(String path, String defaultValue) {
        return net.md_5.bungee.api.ChatColor.translateAlternateColorCodes('&',
                getConfig().getString(path, defaultValue));
    }

    public String getMessage(String path) {
        return getMessage(path, path);
    }

    private void initializeGuiManager() {
        guiManager = new GuiManager(this);
        getLogger().info("GUI Manager initialized");
    }

    private void initializeAnimationManager() {
        animationManager = new AnimationManager(this);
        getLogger().info("Animation Manager initialized");
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new InventoryListener(this), this);
        getLogger().info("Event listeners registered");
    }

    private void startCleanupTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (guiManager != null) {
                    guiManager.cleanupExpiredGuis();
                }
            }
        }.runTaskTimer(this, 20 * 60 * 5, 20 * 60 * 5);
    }

    public GuiManager getGuiManager() {
        return guiManager;
    }

    public PlaceholderAPIIntegration getPlaceholderAPIIntegration() {
        return placeholderAPIIntegration;
    }

    public boolean isPlaceholderAPIAvailable() {
        return placeholderAPIAvailable;
    }

    public AnimationManager getAnimationManager() {
        return animationManager;
    }
}
