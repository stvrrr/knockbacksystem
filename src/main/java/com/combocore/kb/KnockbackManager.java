package com.combocore.kb;

import com.combocore.ComboCorePlugin;
import com.combocore.util.DebugUtil;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Random;

/**
 * Applies custom knockback logic to entities.
 */
public final class KnockbackManager {

    private final ComboCorePlugin plugin;
    private final Random random = new Random();

    public KnockbackManager(ComboCorePlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Applies a combo-friendly knockback to the victim.
     */
    public void applyKnockback(Player attacker, LivingEntity victim, KnockbackProfile profile) {
        if (attacker == null || victim == null || profile == null || !profile.isEnabled()) {
            return;
        }

        KnockbackProfile.KnockbackSettings settings = profile.getKnockbackSettings();
        Vector direction = attacker.getLocation().getDirection().clone().setY(0).normalize();
        if (direction.lengthSquared() == 0) {
            direction = new Vector(0, 0, 1);
        }

        double horizontal = settings.getHorizontal();
        if (attacker.isSprinting()) {
            horizontal *= settings.getSprintMultiplier();
        }

        Vector knockback = direction.multiply(horizontal);

        if (settings.isRandomization()) {
            double randomX = (random.nextDouble() - 0.5) * settings.getRandomFraction();
            double randomZ = (random.nextDouble() - 0.5) * settings.getRandomFraction();
            knockback.add(new Vector(randomX, 0, randomZ));
        }

        double vertical = Math.min(settings.getVertical(), settings.getMaxVertical());
        if (!victim.isOnGround()) {
            vertical *= settings.getAirMultiplier();
        }
        knockback.setY(vertical);

        if (settings.isExtraCombo() && victim.isOnGround()) {
            knockback.setY(knockback.getY() + 0.03);
        }

        if (settings.getFriction() > 0 && settings.getFriction() < 1) {
            knockback.multiply(settings.getFriction());
        }

        double length = knockback.length();
        double cap = settings.getVelocityCap();
        if (cap > 0 && length > cap) {
            knockback.multiply(cap / length);
        }

        victim.setVelocity(knockback);
        DebugUtil.log(this.plugin, "Applied knockback to %s: %s", victim.getName(), formatVector(knockback));
    }

    private String formatVector(Vector vector) {
        if (vector == null) {
            return "null";
        }
        return String.format("x=%.3f y=%.3f z=%.3f", vector.getX(), vector.getY(), vector.getZ());
    }
}
