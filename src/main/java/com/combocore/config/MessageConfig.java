package com.combocore.config;

import com.combocore.ComboCorePlugin;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

/**
 * Handles message loading from messages.yml.
 */
public final class MessageConfig {

    private final ComboCorePlugin plugin;
    private FileConfiguration messages;

    public MessageConfig(ComboCorePlugin plugin) {
        this.plugin = plugin;
        File messageFile = new File(plugin.getDataFolder(), "messages.yml");
        if (!messageFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        this.messages = YamlConfiguration.loadConfiguration(messageFile);
    }

    public void reload() {
        File messageFile = new File(plugin.getDataFolder(), "messages.yml");
        this.messages = YamlConfiguration.loadConfiguration(messageFile);
    }

    public String get(String path) {
        String value = messages.getString(path);
        if (value == null) {
            return "&cMissing message: " + path;
        }
        return ChatColor.translateAlternateColorCodes('&', value);
    }

    public String prefix() {
        return get("messages.prefix");
    }
}
