package ru.privatenull.actions;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import ru.privatenull.util.ColorUtil;

import java.util.List;

public class ActionExecutor {

    public static void execute(Player player, List<String> actions) {
        if (actions == null || actions.isEmpty()) return;
        for (String action : actions) {
            if (action.startsWith("[Message] ")) {
                String msg = action.substring(10);
                player.sendMessage(ColorUtil.colorize(msg));
            } else if (action.startsWith("[Sound] ")) {
                String soundName = action.substring(8).trim();
                try {
                    Sound sound = Sound.valueOf(soundName);
                    player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
                } catch (IllegalArgumentException ignored) {}
            } else if (action.startsWith("[Command] ")) {
                String cmd = action.substring(10).replace("{player}", player.getName());
                player.getServer().dispatchCommand(player.getServer().getConsoleSender(), cmd);
            } else if (action.startsWith("[PlayerCommand] ")) {
                String cmd = action.substring(16).replace("{player}", player.getName());
                player.performCommand(cmd);
            } else if (action.startsWith("[Title] ")) {
                String raw = action.substring(8);
                String[] parts = raw.split(";", 3);
                String title = parts.length > 0 ? ColorUtil.colorize(parts[0]) : "";
                String subtitle = parts.length > 1 ? ColorUtil.colorize(parts[1]) : "";
                player.sendTitle(title, subtitle, 10, 40, 10);
            }
        }
    }
}
