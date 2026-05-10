package com.combocore.commands;

import com.combocore.ComboCorePlugin;
import com.combocore.config.ComboConfig;
import com.combocore.config.MessageConfig;
import com.combocore.kb.KnockbackManager;
import com.combocore.kb.KnockbackProfile;
import com.combocore.profiles.ProfileManager;
import com.combocore.util.DebugUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Handles all /combocore commands and tab completion.
 */
public final class ComboCoreCommand implements CommandExecutor, TabCompleter {

    private final ComboCorePlugin plugin;
    private final ComboConfig comboConfig;
    private final MessageConfig messageConfig;
    private final ProfileManager profileManager;
    private final KnockbackManager knockbackManager;

    public ComboCoreCommand(ComboCorePlugin plugin, ComboConfig comboConfig, MessageConfig messageConfig, ProfileManager profileManager, KnockbackManager knockbackManager) {
        this.plugin = plugin;
        this.comboConfig = comboConfig;
        this.messageConfig = messageConfig;
        this.profileManager = profileManager;
        this.knockbackManager = knockbackManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return sendUsage(sender);
        }

        String subcommand = args[0].toLowerCase(Locale.ROOT);
        switch (subcommand) {
            case "reload" -> handleReload(sender);
            case "profile" -> handleProfile(sender, args);
            case "info" -> handleInfo(sender);
            case "testkb" -> handleTestKb(sender);
            default -> sendUsage(sender);
        }
        return true;
    }

    private boolean sendUsage(CommandSender sender) {
        sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.invalid-usage"));
        return true;
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission(comboConfig.getPermissionReload())) {
            sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.no-permission"));
            return;
        }
        try {
            plugin.reloadConfig();
            profileManager.reloadProfiles();
            plugin.getProfileConfig().loadProfiles();
            messageConfig.reload();
            plugin.getCombatManager().applyAttackSpeedToOnlinePlayers();
            sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.reload-success"));
        } catch (Exception ex) {
            sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.reload-fail"));
            plugin.getLogger().warning("Failed to reload ComboCore: " + ex.getMessage());
        }
    }

    private void handleProfile(CommandSender sender, String[] args) {
        if (!sender.hasPermission(comboConfig.getPermissionProfile())) {
            sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.no-permission"));
            return;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.error-no-world"));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.missing-profile"));
            return;
        }
        String profileName = args[1].toLowerCase(Locale.ROOT);
        if (!profileManager.hasProfile(profileName)) {
            sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.profile-not-found").replace("%profile%", profileName));
            return;
        }
        profileManager.setWorldProfile(player.getWorld().getName(), profileName);
        sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.profile-switched")
                .replace("%profile%", profileName)
                .replace("%world%", player.getWorld().getName()));
    }

    private void handleInfo(CommandSender sender) {
        sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.info-title").replace("%version%", plugin.getDescription().getVersion()));
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', messageConfig.get("messages.info-text")));
    }

    private void handleTestKb(CommandSender sender) {
        if (!sender.hasPermission(comboConfig.getPermissionTestKb())) {
            sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.no-permission"));
            return;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.error-no-world"));
            return;
        }
        KnockbackProfile profile = profileManager.getProfileForWorld(player.getWorld());
        if (profile == null) {
            sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.profile-not-found").replace("%profile%", comboConfig.getDefaultProfile()));
            return;
        }
        knockbackManager.applyKnockback(player, player, profile);
        sender.sendMessage(messageConfig.prefix() + messageConfig.get("messages.testkb-used"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filterList(List.of("reload", "profile", "info", "testkb"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("profile")) {
            return filterList(new ArrayList<>(profileManager.getProfiles().keySet()), args[1]);
        }
        return Collections.emptyList();
    }

    private List<String> filterList(List<String> options, String prefix) {
        if (prefix == null || prefix.isBlank()) {
            return options;
        }
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(lower)) {
                matches.add(option);
            }
        }
        return matches;
    }
}
