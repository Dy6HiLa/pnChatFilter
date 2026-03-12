package ru.privatenull.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import ru.privatenull.actions.ActionExecutor;
import ru.privatenull.filter.FilterManager;
import ru.privatenull.filter.FilterResult;
import ru.privatenull.pnChatFilter;
import ru.privatenull.util.ModerNotifier;

import java.util.List;

public class ChatListener implements Listener {

    private final pnChatFilter plugin;

    public ChatListener(pnChatFilter plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("pnchatfilter.bypass.all")) return;

        String message = PlainTextComponentSerializer.plainText().serialize(event.message());

        FilterResult result = runFilters(player, message);
        if (result == null) return;

        if (!result.isPassed()) {
            applyResult(event, player, message, result);
            plugin.getServer().getScheduler().runTask(plugin,
                    () -> ModerNotifier.notify(player, message, result.getType(), "chat"));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("pnchatfilter.bypass.all")) return;

        String fullCommand = event.getMessage();
        FilterManager fm = plugin.getFilterManager();

        String arg = fm.extractCommandArg(fullCommand);
        if (arg == null || arg.isEmpty()) return;

        FilterResult result = runFilters(player, arg);
        if (result == null || result.isPassed()) return;

        switch (result.getType()) {
            case HIGH_TARGET -> {
                event.setCancelled(true);
                fireActions(player, "highTargetDetected");
                plugin.getServer().getScheduler().runTask(plugin,
                        () -> ModerNotifier.notify(player, arg, result.getType(), "команда"));
            }
            case LOW_TARGET -> {
                if (result.hasModifiedMessage()) {
                    event.setMessage(fullCommand.replace(arg, result.getModifiedMessage()));
                    fireActions(player, "lowTargetReplacement");
                } else {
                    event.setCancelled(true);
                    fireActions(player, "lowTargetDeleted");
                }
                plugin.getServer().getScheduler().runTask(plugin,
                        () -> ModerNotifier.notify(player, arg, result.getType(), "команда"));
            }
            case UTF_BLOCKED -> {
                event.setCancelled(true);
                fireActions(player, "utfSymbolsDetected");
                plugin.getServer().getScheduler().runTask(plugin,
                        () -> ModerNotifier.notify(player, arg, result.getType(), "команда"));
            }
            case CAPS_BLOCKED -> {
                if (result.hasModifiedMessage()) {
                    event.setMessage(fullCommand.replace(arg, result.getModifiedMessage()));
                }
                fireActions(player, "capsDetected");
                plugin.getServer().getScheduler().runTask(plugin,
                        () -> ModerNotifier.notify(player, arg, result.getType(), "команда"));
            }
            case IP_BLOCKED -> {
                event.setCancelled(true);
                fireActions(player, "ipAddressDetected");
                plugin.getServer().getScheduler().runTask(plugin,
                        () -> ModerNotifier.notify(player, arg, result.getType(), "команда"));
            }
            default -> {}
        }
    }

    private FilterResult runFilters(Player player, String message) {
        FilterManager fm = plugin.getFilterManager();

        if (!player.hasPermission("pnchatfilter.bypass.ads")) {
            FilterResult r = fm.checkIp(message);
            if (!r.isPassed()) return r;
        }

        if (!player.hasPermission("pnchatfilter.bypass.utf")) {
            FilterResult r = fm.checkUtf(message);
            if (!r.isPassed()) return r;
        }

        if (!player.hasPermission("pnchatfilter.bypass.caps")) {
            FilterResult r = fm.checkCaps(message);
            if (!r.isPassed()) return r;
        }

        if (!player.hasPermission("pnchatfilter.bypass.words")) {
            FilterResult r = fm.checkWords(message);
            if (!r.isPassed()) return r;
        }

        return FilterResult.PASS;
    }

    private void applyResult(AsyncChatEvent event, Player player, String originalMessage, FilterResult result) {
        switch (result.getType()) {
            case HIGH_TARGET -> {
                event.setCancelled(true);
                fireActions(player, "highTargetDetected");
            }
            case LOW_TARGET -> {
                if (result.hasModifiedMessage()) {
                    event.message(Component.text(result.getModifiedMessage()));
                    fireActions(player, "lowTargetReplacement");
                } else {
                    event.setCancelled(true);
                    fireActions(player, "lowTargetDeleted");
                }
            }
            case UTF_BLOCKED -> {
                event.setCancelled(true);
                fireActions(player, "utfSymbolsDetected");
            }
            case CAPS_BLOCKED -> {
                if (result.hasModifiedMessage()) {
                    event.message(Component.text(result.getModifiedMessage()));
                }
                fireActions(player, "capsDetected");
            }
            case IP_BLOCKED -> {
                event.setCancelled(true);
                fireActions(player, "ipAddressDetected");
            }
            default -> {}
        }
    }

    private void fireActions(Player player, String actionKey) {
        List<String> actions = plugin.getConfig().getStringList("actions." + actionKey);
        plugin.getServer().getScheduler().runTask(plugin, () -> ActionExecutor.execute(player, actions));
    }
}