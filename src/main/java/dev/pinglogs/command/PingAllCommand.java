package dev.pinglogs.command;

import dev.pinglogs.ping.PingFormatter;
import dev.pinglogs.ping.PlayerPing;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public final class PingAllCommand implements CommandExecutor, TabCompleter {

    public static final String PERMISSION = "pinglogs.pingall";

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (!isAllowed(sender)) {
            sender.sendMessage(PingFormatter.permissionDeniedMessage());
            return true;
        }

        if (args.length > 0) {
            sender.sendMessage(PingFormatter.usageMessage());
            return true;
        }

        List<PlayerPing> snapshots = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            snapshots.add(new PlayerPing(player.getName(), player.getPing()));
        }

        if (snapshots.isEmpty()) {
            sender.sendMessage(PingFormatter.emptyMessage());
            return true;
        }

        for (var line : PingFormatter.format(snapshots)) {
            sender.sendMessage(line);
        }
        return true;
    }

    @Override
    public @NotNull List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String alias,
            @NotNull String[] args
    ) {
        return List.of();
    }

    static boolean isAllowed(@NotNull CommandSender sender) {
        // Console always has access. OP players receive pinglogs.pingall because
        // the node defaults to op; non-OP players need an explicit grant.
        return sender instanceof ConsoleCommandSender || sender.hasPermission(PERMISSION);
    }
}
