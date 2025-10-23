package com.elanti.profilegui.animation;

import com.elanti.profilegui.ProfileGuiPlugin;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AnimationManager {

    private final ProfileGuiPlugin plugin;
    private final Map<UUID, BukkitTask> animationTasks;
    private final Map<String, AnimationConfig> animations;
    private boolean animationsEnabled;
    private final Map<String, Integer> animationCounters;

    public AnimationManager(ProfileGuiPlugin plugin) {
        this.plugin = plugin;
        this.animationTasks = new ConcurrentHashMap<>();
        this.animations = new HashMap<>();
        this.animationCounters = new ConcurrentHashMap<>();
        this.animationsEnabled = plugin.getConfig().getBoolean("animations.enabled", true);

        loadAnimations();
    }

    private void loadAnimations() {
        if (!animationsEnabled) {
            plugin.getLogger().info("Animaciones deshabilitadas en config.yml");
            return;
        }

        // Cargar animaciones desde config
        if (plugin.getConfig().contains("animations.animations")) {
            for (String animationName : plugin.getConfig().getConfigurationSection("animations.animations")
                    .getKeys(false)) {
                String path = "animations.animations." + animationName;

                AnimationConfig config = new AnimationConfig();
                config.name = animationName;
                config.enabled = plugin.getConfig().getBoolean(path + ".enabled", true);
                config.interval = plugin.getConfig().getInt(path + ".interval", 20); // ticks
                config.materials = plugin.getConfig().getStringList(path + ".materials");
                config.displayNames = plugin.getConfig().getStringList(path + ".display-names");
                config.lore = plugin.getConfig().getStringList(path + ".lore");
                config.slots = plugin.getConfig().getIntegerList(path + ".slots");

                animations.put(animationName, config);
                plugin.getLogger().info("Animación cargada: " + animationName);
            }
        }
    }

    public void startAnimation(Player player, Inventory inventory) {
        if (!animationsEnabled) {
            plugin.debugLog("Animaciones deshabilitadas, no se iniciará animación para " + player.getName());
            return;
        }

        UUID playerId = player.getUniqueId();

        // Detener animación anterior si existe
        stopAnimation(player);

        plugin.debugLog("Iniciando animación para " + player.getName() + " con " + animations.size()
                + " animaciones configuradas");

        // Crear tarea de animación
        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline() || !inventory.getViewers().contains(player)) {
                    plugin.debugLog("Deteniendo animación para " + player.getName()
                            + " - jugador offline o inventario cerrado");
                    stopAnimation(player);
                    return;
                }

                animateInventory(inventory);
            }
        }.runTaskTimer(plugin, 0L, 1L); // Ejecutar cada tick

        animationTasks.put(playerId, task);
        plugin.debugLog("Animación iniciada para " + player.getName());
    }

    public void stopAnimation(Player player) {
        UUID playerId = player.getUniqueId();
        BukkitTask task = animationTasks.remove(playerId);
        if (task != null) {
            task.cancel();
        }
    }

    private void animateInventory(Inventory inventory) {
        for (AnimationConfig config : animations.values()) {
            if (!config.enabled) {
                continue;
            }

            // Obtener o inicializar contador para esta animación
            String counterKey = config.name;
            int currentCount = animationCounters.getOrDefault(counterKey, 0);

            // Incrementar contador
            currentCount++;
            animationCounters.put(counterKey, currentCount);

            // Verificar si es tiempo de animar
            if (currentCount < config.interval) {
                continue;
            }

            // Resetear contador
            animationCounters.put(counterKey, 0);

            plugin.debugLog("Animando " + config.name + " (contador: " + currentCount + ")");
            animateSlots(inventory, config);
        }
    }

    private void animateSlots(Inventory inventory, AnimationConfig config) {
        if (config.materials.isEmpty() || config.slots.isEmpty())
            return;

        // Obtener contador global para esta animación
        String counterKey = config.name + "_frame";
        int frameCount = animationCounters.getOrDefault(counterKey, 0);

        // Calcular el índice del material
        int materialIndex = frameCount % config.materials.size();
        String materialName = config.materials.get(materialIndex);

        // Incrementar contador de frame
        animationCounters.put(counterKey, frameCount + 1);

        try {
            Material material = Material.valueOf(materialName.toUpperCase());

            for (int slot : config.slots) {
                if (slot >= 0 && slot < inventory.getSize()) {
                    // Solo animar si el slot contiene un item de fondo o está vacío
                    ItemStack currentItem = inventory.getItem(slot);
                    if (isBackgroundSlot(currentItem, slot)) {
                        ItemStack item = createAnimatedItem(material, config, materialIndex);
                        inventory.setItem(slot, item);
                    }
                }
            }

            plugin.debugLog("Aplicando material " + materialName + " (índice: " + materialIndex + ") a "
                    + config.slots.size() + " slots");
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Material inválido en animación " + config.name + ": " + materialName);
        }
    }

    private boolean isBackgroundSlot(ItemStack item, int slot) {
        if (item == null) {
            return true; // Slot vacío puede ser animado
        }

        // Verificar si es un item de fondo (vidrio coloreado)
        Material material = item.getType();
        if (material.name().contains("STAINED_GLASS_PANE") ||
                material.name().contains("GLASS_PANE")) {
            return true;
        }

        // Verificar si el item tiene el nombre de fondo por defecto
        if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
            String displayName = item.getItemMeta().displayName().toString();
            if (displayName.contains("§7") || displayName.trim().isEmpty()) {
                return true;
            }
        }

        // Slots específicos que siempre deben ser de fondo (bordes del inventario)
        int inventorySize = 54; // Tamaño estándar del inventario del perfil
        if (slot < 9 || slot >= inventorySize - 9 || slot % 9 == 0 || slot % 9 == 8) {
            return true;
        }

        // Obtener slots de contenido desde la configuración
        int[] contentSlots = getContentSlotsFromConfig();
        for (int contentSlot : contentSlots) {
            if (slot == contentSlot) {
                return false; // No animar slots de contenido
            }
        }

        return false;
    }

    private int[] getContentSlotsFromConfig() {
        // Slots por defecto si no hay configuración
        int[] defaultSlots = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 22 };

        try {
            // Obtener todos los slots configurados
            java.util.List<Integer> contentSlots = new java.util.ArrayList<>();

            org.bukkit.configuration.ConfigurationSection slotsConfig = plugin.getConfig()
                    .getConfigurationSection("profile-gui.slots");
            if (slotsConfig != null) {
                for (String slotKey : slotsConfig.getKeys(false)) {
                    try {
                        int slot = Integer.parseInt(slotKey);
                        org.bukkit.configuration.ConfigurationSection slotConfig = slotsConfig
                                .getConfigurationSection(slotKey);

                        if (slotConfig != null && slotConfig.getBoolean("enabled", true)) {
                            contentSlots.add(slot);
                        }
                    } catch (NumberFormatException e) {
                        // Ignorar slots inválidos
                    }
                }
            }

            // Agregar slot de la cabeza del jugador (centro)
            contentSlots.add(22);

            // Convertir a array
            return contentSlots.stream().mapToInt(Integer::intValue).toArray();

        } catch (Exception e) {
            plugin.getLogger().warning("Error obteniendo slots de contenido desde configuración: " + e.getMessage());
            return defaultSlots;
        }
    }

    private ItemStack createAnimatedItem(Material material, AnimationConfig config, int frameIndex) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            // Nombre personalizado
            if (frameIndex < config.displayNames.size()) {
                String displayName = config.displayNames.get(frameIndex);
                if (displayName != null && !displayName.isEmpty()) {
                    meta.displayName(net.kyori.adventure.text.Component.text(displayName.replace("&", "§")));
                }
            }

            // Lore personalizado
            if (!config.lore.isEmpty()) {
                List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
                for (String loreLine : config.lore) {
                    lore.add(net.kyori.adventure.text.Component.text(loreLine.replace("&", "§")));
                }
                meta.lore(lore);
            }
        }

        return item;
    }

    public void reloadAnimations() {
        // Detener todas las animaciones
        for (BukkitTask task : animationTasks.values()) {
            task.cancel();
        }
        animationTasks.clear();

        // Recargar configuraciones
        animations.clear();
        animationsEnabled = plugin.getConfig().getBoolean("animations.enabled", true);
        loadAnimations();

        plugin.getLogger().info("Animaciones recargadas");
    }

    public boolean isAnimationsEnabled() {
        return animationsEnabled;
    }

    public void setAnimationsEnabled(boolean enabled) {
        this.animationsEnabled = enabled;
        if (!enabled) {
            // Detener todas las animaciones
            for (BukkitTask task : animationTasks.values()) {
                task.cancel();
            }
            animationTasks.clear();
        }
    }

    public void cleanup() {
        for (BukkitTask task : animationTasks.values()) {
            task.cancel();
        }
        animationTasks.clear();
    }

    public static class AnimationConfig {
        public String name;
        public boolean enabled;
        public int interval;
        public List<String> materials;
        public List<String> displayNames;
        public List<String> lore;
        public List<Integer> slots;

        public AnimationConfig() {
            this.materials = new ArrayList<>();
            this.displayNames = new ArrayList<>();
            this.lore = new ArrayList<>();
            this.slots = new ArrayList<>();
        }
    }
}
