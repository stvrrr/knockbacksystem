package com.combocore.listeners;

import com.combocore.combat.CombatManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Applies player-specific combat adjustments when they join the server.
 */
public final class PlayerJoinListener implements Listener {

    private final CombatManager combatManager;

    public PlayerJoinListener(CombatManager combatManager) {
        this.combatManager = combatManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        combatManager.applyAttackSpeed(event.getPlayer());
    }
}
