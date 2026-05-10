package com.combocore.util;

import com.combocore.ComboCorePlugin;
import org.bukkit.ChatColor;

import java.util.Locale;

/**
 * Utility for debugging and verbose logging when debug mode is enabled.
 */
public final class DebugUtil {

    public static void info(ComboCorePlugin plugin, String message) {
        if (plugin == null || !plugin.getComboConfig().isDebug()) {
            return;
        }
        plugin.getLogger().info("[ComboCore DEBUG] " + message);
    }

    public static void log(ComboCorePlugin plugin, String format, Object... args) {
        if (plugin == null || !plugin.getComboConfig().isDebug()) {
            return;
        }
        plugin.getLogger().info("[ComboCore DEBUG] " + String.format(Locale.ROOT, format, args));
    }

    public static String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input);
    }
}
