package com.combocore.listeners;

import com.combocore.ComboCorePlugin;
import com.combocore.combat.CombatManager;
import com.combocore.config.ComboConfig;
import com.combocore.kb.KnockbackProfile;
import com.combocore.kb.KnockbackManager;
import com.combocore.profiles.ProfileManager;
import com.combocore.util.DebugUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;

/**
 * Intercepts combat events to apply custom knockback and combat modifiers.
 */
public final class EntityDamageByEntityListener implements Listener {

    private final ComboCorePlugin plugin;
    private final ComboConfig comboConfig;
    private final ProfileManager profileManager;
    private final KnockbackManager knockbackManager;
    private final CombatManager combatManager;

    public EntityDamageByEntityListener(ComboCorePlugin plugin, ComboConfig comboConfig, ProfileManager profileManager, KnockbackManager knockbackManager, CombatManager combatManager) {
        this.plugin = plugin;
        this.comboConfig = comboConfig;
        this.profileManager = profileManager;
        this.knockbackManager = knockbackManager;
        this.combatManager = combatManager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();
        if (!(damager instanceof Player attacker)) {
            return;
        }

        Entity targetEntity = event.getEntity();
        if (!(targetEntity instanceof LivingEntity victim)) {
            return;
        }

        KnockbackProfile profile = profileManager.getProfileForWorld(attacker.getWorld());
        if (profile == null || !profile.isEnabled()) {
            return;
        }

        if (combatManager.shouldDisableShield(profile) && victim instanceof Player defendingPlayer) {
            ItemStack activeItem = defendingPlayer.getActiveItem();
            if (defendingPlayer.isHandRaised() && activeItem != null && activeItem.getType() == Material.SHIELD) {
                event.setDamage(event.getDamage());
            }
        }

        if (combatManager.shouldApplyCritModifier(profile) && event.isCritical()) {
            double adjusted = event.getDamage() * profile.getCombatSettings().getCritModifier();
            event.setDamage(Math.max(0.0, adjusted));
        }

        int noDamageTicks = combatManager.getNoDamageTicks(profile);
        if (victim instanceof Player playerVictim) {
            playerVictim.setMaximumNoDamageTicks(Math.max(0, noDamageTicks));
        } else {
            victim.setMaximumNoDamageTicks(Math.max(0, noDamageTicks));
        }

        int hitDelay = combatManager.getHitDelay(profile);
        if (hitDelay >= 0) {
            victim.setMaximumNoDamageTicks(hitDelay);
        }

        Bukkit.getScheduler().runTask(plugin, () -> knockbackManager.applyKnockback(attacker, victim, profile));
        DebugUtil.log(plugin, "Combat event handled for %s with profile %s", attacker.getName(), profile.getId());
    }
}
