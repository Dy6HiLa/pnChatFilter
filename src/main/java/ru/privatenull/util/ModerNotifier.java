package ru.privatenull.util;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.privatenull.filter.FilterResult;
import ru.privatenull.pnChatFilter;

import java.util.List;

public class ModerNotifier {

    private static final String PERM = "pnchatfilter.moder";

    public static void notify(Player violator, String originalMessage, FilterResult.Type type, String source) {
        pnChatFilter plugin = pnChatFilter.getInstance();

        if (!plugin.getConfig().getBoolean("moder-notify.enabled", true)) return;

        List<String> format = plugin.getConfig().getStringList("moder-notify.format");
        if (format.isEmpty()) return;

        String violationType = getViolationName(type);
        String truncated = truncate(originalMessage, 50);

        for (Player mod : Bukkit.getOnlinePlayers()) {
            if (!mod.hasPermission(PERM) || mod.equals(violator)) continue;
            for (String line : format) {
                String built = line
                        .replace("{player}", violator.getName())
                        .replace("{type}", violationType)
                        .replace("{message}", truncated)
                        .replace("{source}", source)
                        .replace("{world}", violator.getWorld().getName());
                mod.sendMessage(built);
            }
        }
    }

    private static String getViolationName(FilterResult.Type type) {
        return switch (type) {
            case HIGH_TARGET -> "Запрещённые слова (highTarget)";
            case LOW_TARGET -> "Мат/слова (lowTarget)";
            case UTF_BLOCKED -> "Запрещённые символы (UTF)";
            case CAPS_BLOCKED -> "Капслок (CAPS)";
            case IP_BLOCKED -> "IP-адрес (ANTI-ADS)";
            case SIGN_BLOCKED -> "Табличка (SIGN)";
            default -> "Неизвестно";
        };
    }

    private static String truncate(String s, int max) {
        if (s == null) return "—";
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }
}