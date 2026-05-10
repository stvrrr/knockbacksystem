package com.combocore;

import com.combocore.commands.ComboCoreCommand;
import com.combocore.config.ComboConfig;
import com.combocore.config.MessageConfig;
import com.combocore.config.ProfileConfig;
import com.combocore.combat.CombatManager;
import com.combocore.kb.KnockbackManager;
import com.combocore.listeners.EntityDamageByEntityListener;
import com.combocore.profiles.ProfileManager;
import com.combocore.util.DebugUtil;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main ComboCore plugin class.
 * Initializes managers, registers commands and event listeners.
 */
public final class ComboCorePlugin extends JavaPlugin {

    private ComboConfig comboConfig;
    private MessageConfig messageConfig;
    private ProfileConfig profileConfig;
    private ProfileManager profileManager;
    private KnockbackManager knockbackManager;
    private CombatManager combatManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("messages.yml", false);
        saveResource("profiles.yml", false);

        comboConfig = new ComboConfig(this);
        messageConfig = new MessageConfig(this);
        profileConfig = new ProfileConfig(this);
        profileManager = new ProfileManager(this, comboConfig, profileConfig);
        knockbackManager = new KnockbackManager(this);
        combatManager = new CombatManager(this, comboConfig, profileManager);

        registerListeners();
        registerCommands();
        profileManager.saveLockedWorldProfiles();
        combatManager.applyAttackSpeedToOnlinePlayers();
        DebugUtil.info(this, "ComboCore enabled and ready for combo PvP.");
    }

    @Override
    public void onDisable() {
        profileConfig.saveProfiles();
        saveConfig();
        DebugUtil.info(this, "ComboCore disabled.");
    }

    private void registerListeners() {
        Bukkit.getPluginManager().registerEvents(new EntityDamageByEntityListener(this, comboConfig, profileManager, knockbackManager, combatManager), this);
        Bukkit.getPluginManager().registerEvents(combatManager, this);
    }

    private void registerCommands() {
        ComboCoreCommand command = new ComboCoreCommand(this, comboConfig, messageConfig, profileManager, knockbackManager);
        getCommand("combocore").setExecutor(command);
        getCommand("combocore").setTabCompleter(command);
    }

    public ComboConfig getComboConfig() {
        return comboConfig;
    }

    public MessageConfig getMessageConfig() {
        return messageConfig;
    }

    public ProfileConfig getProfileConfig() {
        return profileConfig;
    }

    public ProfileManager getProfileManager() {
        return profileManager;
    }

    public KnockbackManager getKnockbackManager() {
        return knockbackManager;
    }

    public CombatManager getCombatManager() {
        return combatManager;
    }
}
