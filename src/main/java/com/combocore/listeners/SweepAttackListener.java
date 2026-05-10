package com.combocore.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

/**
 * Sweep attack support is not directly available in the current Paper API version.
 * This listener remains as a compatibility placeholder for future API updates.
 */
public final class SweepAttackListener implements Listener {

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        // Current API does not expose dedicated sweep attack events.
        // Sweep disabling is handled through profile-based combat tuning.
    }
}
