package fun.nmtcyt.consoleprefix;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class ConsolePrefix extends JavaPlugin implements CommandExecutor, TabCompleter {
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private static final List<String> ROLES = List.of("owner", "admin", "staff", "player", "console", "server", "plugin");

    @Override
    public void onEnable() {
        saveDefaultConfig();
        PluginCommand command = getCommand("consoleprefix");
        if (command == null) {
            getLogger().severe("Command 'consoleprefix' is missing from plugin.yml. Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        command.setExecutor(this);
        command.setTabCompleter(this);
        getLogger().info("ConsolePrefix v" + getPluginMeta().getVersion() + " enabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            send(sender, "<gold>ConsolePrefix</gold> <gray>commands:</gray>");
            send(sender, "<yellow>/cp info</yellow> <gray>- xem trạng thái</gray>");
            send(sender, "<yellow>/cp prefix [role]</yellow> <gray>- xem prefix</gray>");
            send(sender, "<yellow>/cp setprefix <role> <prefix></yellow> <gray>- đổi prefix</gray>");
            send(sender, "<yellow>/cp as <server|plugin|owner|admin|staff|player> <message></yellow> <gray>- gửi thông báo</gray>");
            send(sender, "<yellow>/cp reload</yellow> <gray>- tải lại config</gray>");
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "info" -> {
                send(sender, "<gold>ConsolePrefix</gold> <gray>v" + getPluginMeta().getVersion() + "</gray>");
                send(sender, "<gray>MiniMessage: </gray>" + (getConfig().getBoolean("settings.use-minimessage", true) ? "<green>enabled</green>" : "<red>disabled</red>"));
                send(sender, "<gray>Native console logs are left untouched.</gray>");
                return true;
            }
            case "reload" -> {
                if (!sender.hasPermission("consoleprefix.admin")) return deny(sender);
                reloadConfig();
                send(sender, getConfig().getString("messages.reloaded", "<green>Reloaded.</green>"));
                return true;
            }
            case "prefix" -> {
                if (args.length == 1) {
                    for (String role : ROLES) send(sender, "<gray>" + role + ": </gray>" + getPrefix(role));
                } else {
                    String role = args[1].toLowerCase(Locale.ROOT);
                    if (!ROLES.contains(role)) return usage(sender);
                    send(sender, "<gray>" + role + ": </gray>" + getPrefix(role));
                }
                return true;
            }
            case "setprefix" -> {
                if (!sender.hasPermission("consoleprefix.admin")) return deny(sender);
                if (args.length < 3) return usage(sender);
                String role = args[1].toLowerCase(Locale.ROOT);
                if (!ROLES.contains(role)) return usage(sender);
                String value = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
                getConfig().set("prefixes." + role, value);
                saveConfig();
                send(sender, "<green>Đã cập nhật prefix <yellow>" + role + "</yellow>.</green>");
                return true;
            }
            case "as" -> {
                if (!sender.hasPermission("consoleprefix.use")) return deny(sender);
                if (args.length < 3) return usage(sender);
                String role = args[1].toLowerCase(Locale.ROOT);
                if (!ROLES.contains(role)) return usage(sender);
                if (sender instanceof Player && !getConfig().getBoolean("settings.allow-player-broadcast", false)
                        && !sender.hasPermission("consoleprefix.admin")) return deny(sender);
                String message = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
                Bukkit.broadcast(parse(getPrefix(role) + message));
                return true;
            }
            default -> {
                return usage(sender);
            }
        }
    }

    private boolean deny(CommandSender sender) {
        send(sender, getConfig().getString("messages.no-permission", "<red>No permission.</red>"));
        return true;
    }

    private boolean usage(CommandSender sender) {
        send(sender, getConfig().getString("messages.usage", "<yellow>Use /cp help</yellow>"));
        return true;
    }

    private String getPrefix(String role) {
        return getConfig().getString("prefixes." + role, "");
    }

    private Component parse(String text) {
        if (getConfig().getBoolean("settings.use-minimessage", true)) {
            try {
                return miniMessage.deserialize(text);
            } catch (Exception ignored) {
                return Component.text(text);
            }
        }
        return Component.text(text.replaceAll("<[^>]*>", ""));
    }

    private void send(CommandSender sender, String text) {
        sender.sendMessage(parse(text));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return startsWith(List.of("help", "info", "prefix", "setprefix", "as", "reload"), args[0]);
        if (args.length == 2 && (args[0].equalsIgnoreCase("prefix") || args[0].equalsIgnoreCase("setprefix") || args[0].equalsIgnoreCase("as"))) {
            return startsWith(ROLES, args[1]);
        }
        return List.of();
    }

    private List<String> startsWith(List<String> values, String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String value : values) if (value.startsWith(lower)) result.add(value);
        return result;
    }
}
