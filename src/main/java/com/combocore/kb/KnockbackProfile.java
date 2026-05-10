package com.combocore.kb;

import org.bukkit.configuration.ConfigurationSection;

/**
 * Represents one combat profile including knockback and combat settings.
 */
public final class KnockbackProfile {

    private final String id;
    private final String displayName;
    private final boolean enabled;
    private final KnockbackSettings knockbackSettings;
    private final CombatSettings combatSettings;

    public KnockbackProfile(String id, String displayName, boolean enabled, KnockbackSettings knockbackSettings, CombatSettings combatSettings) {
        this.id = id;
        this.displayName = displayName;
        this.enabled = enabled;
        this.knockbackSettings = knockbackSettings;
        this.combatSettings = combatSettings;
    }

    public static KnockbackProfile fromSection(String id, ConfigurationSection section) {
        String display = section.getString("display-name", id);
        boolean enabled = section.getBoolean("enabled", true);
        ConfigurationSection kbSection = section.getConfigurationSection("knockback");
        ConfigurationSection combatSection = section.getConfigurationSection("combat");
        return new KnockbackProfile(
                id,
                display,
                enabled,
                KnockbackSettings.fromSection(kbSection),
                CombatSettings.fromSection(combatSection)
        );
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public KnockbackSettings getKnockbackSettings() {
        return knockbackSettings;
    }

    public CombatSettings getCombatSettings() {
        return combatSettings;
    }

    public static final class KnockbackSettings {
        private final double horizontal;
        private final double vertical;
        private final double sprintMultiplier;
        private final double airMultiplier;
        private final double friction;
        private final boolean randomization;
        private final double randomFraction;
        private final double velocityCap;
        private final boolean extraCombo;
        private final double maxVertical;

        public KnockbackSettings(double horizontal, double vertical, double sprintMultiplier, double airMultiplier, double friction, boolean randomization, double randomFraction, double velocityCap, boolean extraCombo, double maxVertical) {
            this.horizontal = horizontal;
            this.vertical = vertical;
            this.sprintMultiplier = sprintMultiplier;
            this.airMultiplier = airMultiplier;
            this.friction = friction;
            this.randomization = randomization;
            this.randomFraction = randomFraction;
            this.velocityCap = velocityCap;
            this.extraCombo = extraCombo;
            this.maxVertical = maxVertical;
        }

        public static KnockbackSettings fromSection(ConfigurationSection section) {
            if (section == null) {
                return new KnockbackSettings(0.35, 0.15, 1.1, 1.0, 0.98, false, 0.02, 1.2, true, 0.24);
            }
            return new KnockbackSettings(
                    section.getDouble("horizontal", 0.35),
                    section.getDouble("vertical", 0.155),
                    section.getDouble("sprint-multiplier", 1.12),
                    section.getDouble("air-multiplier", 1.0),
                    section.getDouble("friction", 0.98),
                    section.getBoolean("randomization", false),
                    section.getDouble("random-fraction", 0.02),
                    section.getDouble("velocity-cap", 1.25),
                    section.getBoolean("extra-combo", true),
                    section.getDouble("max-vertical", 0.24)
            );
        }

        public double getHorizontal() {
            return horizontal;
        }

        public double getVertical() {
            return vertical;
        }

        public double getSprintMultiplier() {
            return sprintMultiplier;
        }

        public double getAirMultiplier() {
            return airMultiplier;
        }

        public double getFriction() {
            return friction;
        }

        public boolean isRandomization() {
            return randomization;
        }

        public double getRandomFraction() {
            return randomFraction;
        }

        public double getVelocityCap() {
            return velocityCap;
        }

        public boolean isExtraCombo() {
            return extraCombo;
        }

        public double getMaxVertical() {
            return maxVertical;
        }
    }

    public static final class CombatSettings {
        private final boolean attackCooldown;
        private final double cooldownReduction;
        private final boolean shieldDisabled;
        private final boolean sweepDisabled;
        private final double critModifier;
        private final int hitDelay;
        private final int noDamageTicks;
        private final boolean modernCombat;

        public CombatSettings(boolean attackCooldown, double cooldownReduction, boolean shieldDisabled, boolean sweepDisabled, double critModifier, int hitDelay, int noDamageTicks, boolean modernCombat) {
            this.attackCooldown = attackCooldown;
            this.cooldownReduction = cooldownReduction;
            this.shieldDisabled = shieldDisabled;
            this.sweepDisabled = sweepDisabled;
            this.critModifier = critModifier;
            this.hitDelay = hitDelay;
            this.noDamageTicks = noDamageTicks;
            this.modernCombat = modernCombat;
        }

        public static CombatSettings fromSection(ConfigurationSection section) {
            if (section == null) {
                return new CombatSettings(false, 0.45, true, true, 0.92, 0, 2, true);
            }
            return new CombatSettings(
                    section.getBoolean("attack-cooldown", false),
                    section.getDouble("cooldown-reduction", 0.45),
                    section.getBoolean("shield-disabled", true),
                    section.getBoolean("sweep-disabled", true),
                    section.getDouble("crit-modifier", 0.92),
                    section.getInt("hit-delay", 0),
                    section.getInt("no-damage-ticks", 2),
                    section.getBoolean("modern-combat", true)
            );
        }

        public boolean isAttackCooldown() {
            return attackCooldown;
        }

        public double getCooldownReduction() {
            return cooldownReduction;
        }

        public boolean isShieldDisabled() {
            return shieldDisabled;
        }

        public boolean isSweepDisabled() {
            return sweepDisabled;
        }

        public double getCritModifier() {
            return critModifier;
        }

        public int getHitDelay() {
            return hitDelay;
        }

        public int getNoDamageTicks() {
            return noDamageTicks;
        }

        public boolean isModernCombat() {
            return modernCombat;
        }
    }
}
