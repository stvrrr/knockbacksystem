package com.combocore.config;

import com.combocore.ComboCorePlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Wrapper for the main config.yml values.
 */
public final class ComboConfig {

    private final ComboCorePlugin plugin;

    public ComboConfig(ComboCorePlugin plugin) {
        this.plugin = plugin;
        this.plugin.reloadConfig();
    }

    private FileConfiguration getConfig() {
        return plugin.getConfig();
    }

    public boolean isDebug() {
        return getConfig().getBoolean("debug", false);
    }

    public String getDefaultProfile() {
        return getConfig().getString("default-profile", "combo");
    }

    public boolean useWorldSettings() {
        return getConfig().getBoolean("use-world-settings", true);
    }

    public String getWorldProfile(String worldName) {
        ConfigurationSection section = getConfig().getConfigurationSection("worlds." + worldName);
        if (section == null) {
            return getDefaultProfile();
        }
        return section.getString("profile", getDefaultProfile());
    }

    public void setWorldProfile(String worldName, String profileName) {
        getConfig().set("worlds." + worldName + ".profile", profileName);
        plugin.saveConfig();
    }

    public String getPermissionReload() {
        return getConfig().getString("permissions.reload", "combocore.reload");
    }

    public String getPermissionProfile() {
        return getConfig().getString("permissions.profile", "combocore.profile");
    }

    public String getPermissionAdmin() {
        return getConfig().getString("permissions.admin", "combocore.admin");
    }

    public String getPermissionTestKb() {
        return getConfig().getString("permissions.testkb", "combocore.testkb");
    }
}
