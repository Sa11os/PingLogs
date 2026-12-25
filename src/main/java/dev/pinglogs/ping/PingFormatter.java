package dev.pinglogs.ping;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class PingFormatter {

    public static final int LOW_PING_MAX = 79;
    public static final int MEDIUM_PING_MAX = 149;

    private PingFormatter() {
    }

    public static NamedTextColor colorFor(int ping) {
        if (ping <= LOW_PING_MAX) {
            return NamedTextColor.GREEN;
        }
        if (ping <= MEDIUM_PING_MAX) {
            return NamedTextColor.YELLOW;
        }
        return NamedTextColor.RED;
    }

    public static List<PlayerPing> sortedByPing(List<PlayerPing> players) {
        return players.stream()
                .sorted(Comparator.comparingInt(PlayerPing::ping)
                        .thenComparing(PlayerPing::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public static int averagePing(List<PlayerPing> players) {
        if (players.isEmpty()) {
            return 0;
        }
        long sum = 0L;
        for (PlayerPing player : players) {
            sum += player.ping();
        }
        return (int) Math.round(sum / (double) players.size());
    }

    public static Component emptyMessage() {
        return Component.text("当前没有在线玩家", NamedTextColor.YELLOW);
    }

    public static Component usageMessage() {
        return Component.text("用法: /pingall", NamedTextColor.RED);
    }

    public static Component permissionDeniedMessage() {
        return Component.text("你没有权限使用 /pingall", NamedTextColor.RED);
    }

    public static List<Component> format(List<PlayerPing> players) {
        List<PlayerPing> sorted = sortedByPing(players);
        int average = averagePing(sorted);

        List<Component> lines = new ArrayList<>();
        lines.add(Component.text("======== ", NamedTextColor.DARK_GRAY)
                .append(Component.text("PingLogs", NamedTextColor.AQUA, TextDecoration.BOLD))
                .append(Component.text(" ========", NamedTextColor.DARK_GRAY)));
        lines.add(Component.text("在线玩家: ", NamedTextColor.GRAY)
                .append(Component.text(String.valueOf(sorted.size()), NamedTextColor.WHITE))
                .append(Component.text("  |  平均延迟: ", NamedTextColor.GRAY))
                .append(Component.text(average + "ms", colorFor(average))));
        lines.add(Component.text("------------------------------", NamedTextColor.DARK_GRAY));

        for (PlayerPing player : sorted) {
            String paddedName = String.format("%-16s", player.name());
            lines.add(Component.text(paddedName, NamedTextColor.WHITE)
                    .append(Component.text(player.ping() + "ms", colorFor(player.ping()))));
        }

        lines.add(Component.text("==============================", NamedTextColor.DARK_GRAY));
        return lines;
    }
}
