package ru.privatenull;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import ru.privatenull.filter.FilterManager;
import ru.privatenull.listeners.ChatListener;
import ru.privatenull.listeners.SignListener;

public class pnChatFilter extends JavaPlugin {

    private static pnChatFilter instance;
    private FilterManager filterManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        filterManager = new FilterManager(this);
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        getServer().getPluginManager().registerEvents(new SignListener(this), this);
        getLogger().info("██████╗░██████╗░██╗██╗░░░██╗░█████╗░████████╗███████╗███╗░░██╗██╗░░░██╗██╗░░░░░██╗░░░░░");
        getLogger().info("██╔══██╗██╔══██╗██║██║░░░██║██╔══██╗╚══██╔══╝██╔════╝████╗░██║██║░░░██║██║░░░░░██║░░░░░");
        getLogger().info("██████╔╝██████╔╝██║╚██╗░██╔╝███████║░░░██║░░░█████╗░░██╔██╗██║██║░░░██║██║░░░░░██║░░░░░");
        getLogger().info("██╔═══╝░██╔══██╗██║░╚████╔╝░██╔══██║░░░██║░░░██╔══╝░░██║╚████║██║░░░██║██║░░░░░██║░░░░░");
        getLogger().info("██║░░░░░██║░░██║██║░░╚██╔╝░░██║░░██║░░░██║░░░███████╗██║░╚███║╚██████╔╝███████╗███████╗");
        getLogger().info("╚═╝░░░░░╚═╝░░╚═╝╚═╝░░░╚═╝░░░╚═╝░░╚═╝░░░╚═╝░░░╚══════╝╚═╝░░╚══╝░╚═════╝░╚══════╝╚══════╝");
        getLogger().info("");
        getLogger().info("pnChatFilter включён. Режим: " + getConfig().getString("settings.mode", "replacement"));
    }

    @Override
    public void onDisable() {
        getLogger().info("██████╗░██████╗░██╗██╗░░░██╗░█████╗░████████╗███████╗███╗░░██╗██╗░░░██╗██╗░░░░░██╗░░░░░");
        getLogger().info("██╔══██╗██╔══██╗██║██║░░░██║██╔══██╗╚══██╔══╝██╔════╝████╗░██║██║░░░██║██║░░░░░██║░░░░░");
        getLogger().info("██████╔╝██████╔╝██║╚██╗░██╔╝███████║░░░██║░░░█████╗░░██╔██╗██║██║░░░██║██║░░░░░██║░░░░░");
        getLogger().info("██╔═══╝░██╔══██╗██║░╚████╔╝░██╔══██║░░░██║░░░██╔══╝░░██║╚████║██║░░░██║██║░░░░░██║░░░░░");
        getLogger().info("██║░░░░░██║░░██║██║░░╚██╔╝░░██║░░██║░░░██║░░░███████╗██║░╚███║╚██████╔╝███████╗███████╗");
        getLogger().info("╚═╝░░░░░╚═╝░░╚═╝╚═╝░░░╚═╝░░░╚═╝░░╚═╝░░░╚═╝░░░╚══════╝╚═╝░░╚══╝░╚═════╝░╚══════╝╚══════╝");
        getLogger().info("");
        getLogger().info("pnChatFilter выключен.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("chatfilter")) return false;

        if (!sender.hasPermission("pnchatfilter.admin")) {
            sender.sendMessage("§cНет доступа.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage("§b§lpnChatFilter §8| §7/chatfilter reload");
            sender.sendMessage("§7Режим: §f" + getConfig().getString("settings.mode", "replacement"));
            sender.sendMessage("§7Версия: §f" + getDescription().getVersion());
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            filterManager.reload();
            sender.sendMessage("§8[§bpnChatFilter§8] §aКонфигурация перезагружена.");
            return true;
        }

        sender.sendMessage("§7Использование: §f/chatfilter reload");
        return true;
    }

    public static pnChatFilter getInstance() {
        return instance;
    }

    public FilterManager getFilterManager() {
        return filterManager;
    }
}
