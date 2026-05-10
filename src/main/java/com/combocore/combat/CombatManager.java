package com.combocore.combat;

import com.combocore.ComboCorePlugin;
import com.combocore.config.ComboConfig;
import com.combocore.kb.KnockbackProfile;
import com.combocore.profiles.ProfileManager;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.EventHandler;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Manages combat configuration and applies safe attack speed adjustments.
 */
public final class CombatManager implements Listener {

    private final ComboCorePlugin plugin;
    private final ComboConfig comboConfig;
    private final ProfileManager profileManager;
    private final Map<Player, Double> savedAttackSpeed = new WeakHashMap<>();

    public CombatManager(ComboCorePlugin plugin, ComboConfig comboConfig, ProfileManager profileManager) {
        this.plugin = plugin;
        this.comboConfig = comboConfig;
        this.profileManager = profileManager;
    }

    public void applyAttackSpeedToOnlinePlayers() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            applyAttackSpeed(player);
        }
    }

    public void applyAttackSpeed(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }

        KnockbackProfile profile = profileManager.getProfileForWorld(player.getWorld());
        if (profile == null) {
            return;
        }

        AttributeInstance speedAttribute = player.getAttribute(Attribute.ATTACK_SPEED);
        if (speedAttribute == null) {
            return;
        }

        double original = speedAttribute.getBaseValue();
        savedAttackSpeed.putIfAbsent(player, original);

        double adjusted = original;
        if (profile.getCombatSettings().isAttackCooldown()) {
            adjusted = Math.max(20.0, original * 2.75);
        } else {
            double reduction = profile.getCombatSettings().getCooldownReduction();
            if (reduction > 0 && reduction < 1) {
                adjusted = Math.max(4.0, original / Math.max(0.05, 1.0 - reduction));
            }
        }

        speedAttribute.setBaseValue(adjusted);
    }

    public void restoreAttackSpeed(Player player) {
        if (player == null) {
            return;
        }
        AttributeInstance speedAttribute = player.getAttribute(Attribute.ATTACK_SPEED);
        if (speedAttribute != null && savedAttackSpeed.containsKey(player)) {
            speedAttribute.setBaseValue(savedAttackSpeed.get(player));
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        applyAttackSpeed(event.getPlayer());
    }

    public boolean shouldDisableShield(KnockbackProfile profile) {
        return profile != null && profile.getCombatSettings().isShieldDisabled();
    }

    public boolean shouldDisableSweep(KnockbackProfile profile) {
        return profile != null && profile.getCombatSettings().isSweepDisabled();
    }

    public boolean shouldApplyCritModifier(KnockbackProfile profile) {
        return profile != null && profile.getCombatSettings().getCritModifier() != 1.0;
    }

    public double getCritModifier(KnockbackProfile profile) {
        if (profile == null) {
            return 1.0;
        }
        return profile.getCombatSettings().getCritModifier();
    }

    public int getNoDamageTicks(KnockbackProfile profile) {
        if (profile == null) {
            return 0;
        }
        return profile.getCombatSettings().getNoDamageTicks();
    }

    public int getHitDelay(KnockbackProfile profile) {
        if (profile == null) {
            return 0;
        }
        return profile.getCombatSettings().getHitDelay();
    }
}
