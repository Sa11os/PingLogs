package dev.pinglogs.command;

import dev.pinglogs.ping.PingFormatter;
import dev.pinglogs.ping.PlayerPing;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public final class PingAllCommand implements BasicCommand {

    public static final String PERMISSION = "pinglogs.pingall";

    @Override
    public void execute(@NotNull CommandSourceStack source, @NotNull String[] args) {
        CommandSender sender = source.getSender();
        if (!canUse(sender)) {
            sender.sendMessage(PingFormatter.permissionDeniedMessage());
            return;
        }

        if (args.length > 0) {
            sender.sendMessage(PingFormatter.usageMessage());
            return;
        }

        List<PlayerPing> snapshots = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            snapshots.add(new PlayerPing(player.getName(), player.getPing()));
        }

        if (snapshots.isEmpty()) {
            sender.sendMessage(PingFormatter.emptyMessage());
            return;
        }

        for (var line : PingFormatter.format(snapshots)) {
            sender.sendMessage(line);
        }
    }

    @Override
    public boolean canUse(@NotNull CommandSender sender) {
        // Console always has access. OP players receive pinglogs.pingall because
        // the node defaults to op; non-OP players need an explicit grant.
        return sender instanceof ConsoleCommandSender || sender.hasPermission(PERMISSION);
    }

    @Override
    public @NotNull String permission() {
        return PERMISSION;
    }
}
