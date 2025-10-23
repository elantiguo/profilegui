package com.elanti.profilegui.utils;

import com.elanti.profilegui.ProfileGuiPlugin;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;

public class PlaceholderAPIIntegration {

    private final ProfileGuiPlugin plugin;

    public PlaceholderAPIIntegration(ProfileGuiPlugin plugin) {
        this.plugin = plugin;
    }

    public String setPlaceholders(Player player, String text) {
        if (!plugin.isPlaceholderAPIAvailable()) {
            return text;
        }

        try {
            return PlaceholderAPI.setPlaceholders(player, text);
        } catch (Exception e) {
            plugin.getLogger().warning("Error setting placeholders: " + e.getMessage());
            return text;
        }
    }

    public String setPlaceholders(Player viewer, Player target, String text) {
        if (!plugin.isPlaceholderAPIAvailable()) {
            return text;
        }

        try {
            return PlaceholderAPI.setPlaceholders(viewer, text);
        } catch (Exception e) {
            plugin.getLogger().warning("Error setting placeholders: " + e.getMessage());
            return text;
        }
    }

    public String getFormattedBalance(Player player) {
        if (!plugin.isPlaceholderAPIAvailable()) {
            return "N/A";
        }

        try {
            String balance = PlaceholderAPI.setPlaceholders(player, "%vault_eco_balance_formatted%");
            if (balance != null && !balance.equals("%vault_eco_balance_formatted%")) {
                return balance;
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error getting balance: " + e.getMessage());
        }

        return "N/A";
    }

    public String[] getPlayerStatistics(Player player) {
        if (!plugin.isPlaceholderAPIAvailable()) {
            return new String[0];
        }

        String[] stats = new String[10];
        int index = 0;

        String[] placeholders = {
                "%statistic_player_kills%",
                "%statistic_deaths%",
                "%statistic_mob_kills%",
                "%statistic_animals_bred%",
                "%statistic_fish_caught%",
                "%statistic_times_slept_in_bed%",
                "%statistic_leave_game%",
                "%statistic_play_one_minute%",
                "%player_ping%",
                "%player_time_played%"
        };

        for (String placeholder : placeholders) {
            if (index >= stats.length)
                break;

            try {
                String result = PlaceholderAPI.setPlaceholders(player, placeholder);
                if (result != null && !result.equals(placeholder) && !result.isEmpty()) {
                    stats[index] = getPlaceholderDisplayName(placeholder) + ": " + result;
                    index++;
                }
            } catch (Exception e) {
            }
        }

        return stats;
    }

    private String getPlaceholderDisplayName(String placeholder) {
        switch (placeholder) {
            case "%statistic_player_kills%":
                return "Player Kills";
            case "%statistic_deaths%":
                return "Deaths";
            case "%statistic_mob_kills%":
                return "Mob Kills";
            case "%statistic_animals_bred%":
                return "Animals Bred";
            case "%statistic_fish_caught%":
                return "Fish Caught";
            case "%statistic_times_slept_in_bed%":
                return "Times Slept";
            case "%statistic_leave_game%":
                return "Times Left";
            case "%statistic_play_one_minute%":
                return "Play Time";
            case "%player_ping%":
                return "Ping";
            case "%player_time_played%":
                return "Time Played";
            default:
                return placeholder.replace("%", "").replace("_", " ");
        }
    }

    public boolean isPlaceholderAvailable(String placeholder) {
        if (!plugin.isPlaceholderAPIAvailable()) {
            return false;
        }

        try {
            return PlaceholderAPI.getRegisteredIdentifiers().stream()
                    .anyMatch(identifier -> placeholder.contains(identifier));
        } catch (Exception e) {
            return false;
        }
    }

    public String[] getAvailablePlaceholders(Player player) {
        if (!plugin.isPlaceholderAPIAvailable()) {
            return new String[0];
        }

        try {
            return PlaceholderAPI.getRegisteredIdentifiers().toArray(new String[0]);
        } catch (Exception e) {
            plugin.getLogger().warning("Error getting available placeholders: " + e.getMessage());
            return new String[0];
        }
    }
}
