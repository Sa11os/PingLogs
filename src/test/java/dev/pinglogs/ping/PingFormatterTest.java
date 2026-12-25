package dev.pinglogs.ping;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PingFormatterTest {

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    @Test
    void emptyMessageIsChinese() {
        assertEquals("当前没有在线玩家", PLAIN.serialize(PingFormatter.emptyMessage()));
    }

    @Test
    void permissionDeniedMessageIsChinese() {
        assertEquals("你没有权限使用 /pingall", PLAIN.serialize(PingFormatter.permissionDeniedMessage()));
    }

    @Test
    void colorThresholdsMatchPingQuality() {
        assertEquals(NamedTextColor.GREEN, PingFormatter.colorFor(0));
        assertEquals(NamedTextColor.GREEN, PingFormatter.colorFor(79));
        assertEquals(NamedTextColor.YELLOW, PingFormatter.colorFor(80));
        assertEquals(NamedTextColor.YELLOW, PingFormatter.colorFor(149));
        assertEquals(NamedTextColor.RED, PingFormatter.colorFor(150));
        assertEquals(NamedTextColor.RED, PingFormatter.colorFor(320));
    }

    @Test
    void sortsPlayersByPingThenName() {
        List<PlayerPing> sorted = PingFormatter.sortedByPing(List.of(
                new PlayerPing("Steve", 120),
                new PlayerPing("Alex", 40),
                new PlayerPing("Notch", 40)
        ));

        assertEquals(List.of(
                new PlayerPing("Alex", 40),
                new PlayerPing("Notch", 40),
                new PlayerPing("Steve", 120)
        ), sorted);
    }

    @Test
    void averagePingRoundsToNearestMillisecond() {
        assertEquals(0, PingFormatter.averagePing(List.of()));
        assertEquals(50, PingFormatter.averagePing(List.of(
                new PlayerPing("Alex", 40),
                new PlayerPing("Steve", 60)
        )));
        assertEquals(47, PingFormatter.averagePing(List.of(
                new PlayerPing("Alex", 40),
                new PlayerPing("Steve", 50),
                new PlayerPing("Notch", 50)
        )));
    }

    @Test
    void formatIncludesHeaderCountAverageAndSortedPlayers() {
        List<Component> lines = PingFormatter.format(List.of(
                new PlayerPing("Steve", 180),
                new PlayerPing("Alex", 32)
        ));

        List<String> plain = lines.stream().map(PLAIN::serialize).toList();
        assertEquals("======== PingLogs ========", plain.get(0));
        assertEquals("在线玩家: 2  |  平均延迟: 106ms", plain.get(1));
        assertTrue(plain.get(3).startsWith("Alex"));
        assertTrue(plain.get(3).contains("32ms"));
        assertTrue(plain.get(4).startsWith("Steve"));
        assertTrue(plain.get(4).contains("180ms"));
    }
}
