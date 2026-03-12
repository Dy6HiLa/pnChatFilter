package ru.privatenull.listeners;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.entity.Player;
import ru.privatenull.actions.ActionExecutor;
import ru.privatenull.filter.FilterManager;
import ru.privatenull.filter.FilterResult;
import ru.privatenull.pnChatFilter;
import ru.privatenull.util.ModerNotifier;

import java.util.List;

public class SignListener implements Listener {

    private final pnChatFilter plugin;

    public SignListener(pnChatFilter plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onSign(SignChangeEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("pnchatfilter.bypass.all")) return;

        FilterManager fm = plugin.getFilterManager();

        for (int i = 0; i < event.lines().size(); i++) {
            String line = PlainTextComponentSerializer.plainText().serialize(event.line(i));
            if (line.isEmpty()) continue;

            FilterResult ipResult = !player.hasPermission("pnchatfilter.bypass.ads") ? fm.checkIp(line) : FilterResult.PASS;
            FilterResult utfResult = !player.hasPermission("pnchatfilter.bypass.utf") ? fm.checkUtf(line) : FilterResult.PASS;
            FilterResult wordResult = !player.hasPermission("pnchatfilter.bypass.words") ? fm.checkWords(line) : FilterResult.PASS;

            if (!ipResult.isPassed() || !utfResult.isPassed() || (wordResult.getType() == FilterResult.Type.HIGH_TARGET)) {
                event.setCancelled(true);
                fireSignActions(player);
                FilterResult.Type violationType = !ipResult.isPassed() ? ipResult.getType()
                        : !utfResult.isPassed() ? utfResult.getType()
                        : wordResult.getType();
                final String signText = line;
                plugin.getServer().getScheduler().runTask(plugin,
                        () -> ModerNotifier.notify(player, signText, violationType, "табличка"));
                return;
            }

            if (wordResult.getType() == FilterResult.Type.LOW_TARGET && wordResult.hasModifiedMessage()) {
                event.line(i, net.kyori.adventure.text.Component.text(wordResult.getModifiedMessage()));
            } else if (wordResult.getType() == FilterResult.Type.LOW_TARGET) {
                event.setCancelled(true);
                fireSignActions(player);
                final String signText = line;
                plugin.getServer().getScheduler().runTask(plugin,
                        () -> ModerNotifier.notify(player, signText, FilterResult.Type.LOW_TARGET, "табличка"));
                return;
            }
        }
    }

    private void fireSignActions(Player player) {
        List<String> actions = plugin.getConfig().getStringList("actions.signDetected");
        plugin.getServer().getScheduler().runTask(plugin, () -> ActionExecutor.execute(player, actions));
    }
}