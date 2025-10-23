package com.elanti.profilegui.commands;

import com.elanti.profilegui.ProfileGuiPlugin;
import com.elanti.profilegui.gui.PlayerProfileGui;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PlayerProfileCommand implements CommandExecutor, TabCompleter {

    private final ProfileGuiPlugin plugin;

    public PlayerProfileCommand(ProfileGuiPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Comando reload (disponible para consola y jugadores)
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("profilegui.reload")) {
                sender.sendMessage(plugin.getMessage("messages.no-permission"));
                return true;
            }

            try {
                plugin.reloadConfig();
                plugin.getAnimationManager().reloadAnimations();
                sender.sendMessage(plugin.getMessage("messages.config-reloaded",
                        "&a¡Configuración recargada exitosamente!"));
                plugin.getLogger().info("Configuration reloaded by " + sender.getName());
                return true;
            } catch (Exception e) {
                sender.sendMessage(plugin.getMessage("messages.reload-error",
                        "&cError al recargar la configuración: " + e.getMessage()));
                plugin.getLogger().severe("Error reloading configuration: " + e.getMessage());
                return true;
            }
        }

        // Comando normal (solo para jugadores)
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getMessage("messages.console-cannot-use",
                    "&cThis command can only be used by players!"));
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("profilegui.profile.use")) {
            player.sendMessage(plugin.getMessage("messages.no-permission"));
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(plugin.getMessage("messages.invalid-usage-profile"));
            return true;
        }

        String targetPlayerName = args[0];

        Player targetPlayer = Bukkit.getPlayer(targetPlayerName);
        if (targetPlayer == null) {
            player.sendMessage(plugin.getMessage("messages.player-not-found")
                    .replace("%player%", targetPlayerName));
            return true;
        }

        player.sendMessage(plugin.getMessage("messages.profile-loading")
                .replace("%player%", targetPlayerName));

        PlayerProfileGui profileGui = new PlayerProfileGui(plugin, player, targetPlayer);
        profileGui.openGui();

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> suggestions = new ArrayList<>();

        if (args.length == 1) {
            String partial = args[0].toLowerCase();

            // Si tiene permiso de reload, agregar "reload" a las sugerencias
            if (sender.hasPermission("profilegui.reload") && "reload".startsWith(partial)) {
                suggestions.add("reload");
            }

            // Si es un jugador y tiene permiso de usar el comando, agregar nombres de
            // jugadores
            if (sender instanceof Player && sender.hasPermission("profilegui.profile.use")) {
                List<String> playerNames = Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase().startsWith(partial))
                        .collect(Collectors.toList());
                suggestions.addAll(playerNames);
            }
        }

        return suggestions;
    }
}
