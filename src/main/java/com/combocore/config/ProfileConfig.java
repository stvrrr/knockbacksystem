package com.combocore.config;

import com.combocore.ComboCorePlugin;
import com.combocore.kb.KnockbackProfile;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Loads profile definitions from profiles.yml.
 */
public final class ProfileConfig {

    private final ComboCorePlugin plugin;
    private final File profileFile;
    private FileConfiguration profileConfig;

    public ProfileConfig(ComboCorePlugin plugin) {
        this.plugin = plugin;
        this.profileFile = new File(plugin.getDataFolder(), "profiles.yml");
        if (!profileFile.exists()) {
            plugin.saveResource("profiles.yml", false);
        }
        loadProfiles();
    }

    public void loadProfiles() {
        this.profileConfig = YamlConfiguration.loadConfiguration(profileFile);
    }

    public Map<String, KnockbackProfile> loadAllProfiles() {
        Map<String, KnockbackProfile> profiles = new LinkedHashMap<>();
        ConfigurationSection section = profileConfig.getConfigurationSection("profiles");
        if (section == null) {
            return profiles;
        }

        for (String key : section.getKeys(false)) {
            ConfigurationSection profileSection = section.getConfigurationSection(key);
            if (profileSection == null) {
                continue;
            }
            profiles.put(key.toLowerCase(), KnockbackProfile.fromSection(key.toLowerCase(), profileSection));
        }
        return profiles;
    }

    public KnockbackProfile getProfile(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        return loadAllProfiles().get(key.toLowerCase());
    }

    public void saveProfiles() {
        try {
            profileConfig.save(profileFile);
        } catch (IOException exception) {
            plugin.getLogger().warning("Unable to save profiles.yml: " + exception.getMessage());
        }
    }
}
