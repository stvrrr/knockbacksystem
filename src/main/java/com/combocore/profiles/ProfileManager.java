package com.combocore.profiles;

import com.combocore.ComboCorePlugin;
import com.combocore.config.ComboConfig;
import com.combocore.config.ProfileConfig;
import com.combocore.kb.KnockbackProfile;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles profile lookup, world assignment, and live profile switching.
 */
public final class ProfileManager {

    private final ComboCorePlugin plugin;
    private final ComboConfig comboConfig;
    private final ProfileConfig profileConfig;
    private final Map<String, KnockbackProfile> profiles;

    public ProfileManager(ComboCorePlugin plugin, ComboConfig comboConfig, ProfileConfig profileConfig) {
        this.plugin = plugin;
        this.comboConfig = comboConfig;
        this.profileConfig = profileConfig;
        this.profiles = new LinkedHashMap<>(profileConfig.loadAllProfiles());
    }

    public KnockbackProfile getProfileForWorld(World world) {
        if (world == null) {
            return getDefaultProfile();
        }
        String profileKey = comboConfig.useWorldSettings() ? comboConfig.getWorldProfile(world.getName()) : comboConfig.getDefaultProfile();
        return getProfile(profileKey);
    }

    public KnockbackProfile getProfile(String profileKey) {
        if (profileKey == null || profileKey.isBlank()) {
            return getDefaultProfile();
        }
        return profiles.getOrDefault(profileKey.toLowerCase(), getDefaultProfile());
    }

    public KnockbackProfile getDefaultProfile() {
        return profiles.getOrDefault(comboConfig.getDefaultProfile().toLowerCase(), profiles.values().stream().findFirst().orElse(null));
    }

    public boolean hasProfile(String profileKey) {
        return profileKey != null && profiles.containsKey(profileKey.toLowerCase());
    }

    public Map<String, KnockbackProfile> getProfiles() {
        return Collections.unmodifiableMap(profiles);
    }

    public void reloadProfiles() {
        profileConfig.loadProfiles();
        profiles.clear();
        profiles.putAll(profileConfig.loadAllProfiles());
    }

    public boolean setWorldProfile(String worldName, String profileKey) {
        if (worldName == null || worldName.isBlank() || profileKey == null || profileKey.isBlank()) {
            return false;
        }
        if (!hasProfile(profileKey)) {
            return false;
        }
        comboConfig.setWorldProfile(worldName, profileKey.toLowerCase());
        return true;
    }

    public void saveLockedWorldProfiles() {
        for (World world : Bukkit.getWorlds()) {
            if (!comboConfig.useWorldSettings()) {
                continue;
            }
            String worldProfile = comboConfig.getWorldProfile(world.getName());
            if (!hasProfile(worldProfile)) {
                comboConfig.setWorldProfile(world.getName(), comboConfig.getDefaultProfile());
            }
        }
    }
}
