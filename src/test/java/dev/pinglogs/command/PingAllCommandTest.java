package dev.pinglogs.command;

import dev.pinglogs.ping.PingFormatter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PingAllCommandTest {

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private final PingAllCommand command = new PingAllCommand();
    private final Command bukkitCommand = mock(Command.class);

    @Test
    void pluginYmlDeclaresPingAllWithoutCommandPermissionGate() throws IOException {
        try (InputStream input = PingAllCommandTest.class.getClassLoader().getResourceAsStream("plugin.yml")) {
            assertNotNull(input);
            String pluginYml = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(pluginYml.contains("commands:"));
            assertTrue(pluginYml.contains("pingall:"));
            assertTrue(pluginYml.contains("description: 列出当前所有在线玩家的延迟"));
            assertTrue(pluginYml.contains("usage: /pingall"));
            assertTrue(pluginYml.contains("pinglogs.pingall:"));
            assertTrue(pluginYml.contains("default: op"));
            assertFalse(pluginYml.contains("default: true"));
            // Keep denial handling in the executor so players receive the Chinese message
            // instead of a client-side unknown command.
            assertFalse(pluginYml.contains("permission: pinglogs.pingall"));
            assertFalse(pluginYml.contains("permission-message:"));
        }
    }

    @Test
    void pluginRegistersExecutorFromPluginYmlCommand() throws IOException {
        String pluginSource = Files.readString(Path.of("src/main/java/dev/pinglogs/PingLogsPlugin.java"));
        assertTrue(pluginSource.contains("getCommand(\"pingall\")"));
        assertTrue(pluginSource.contains("setExecutor("));
        assertTrue(pluginSource.contains("setTabCompleter("));
        assertFalse(pluginSource.contains("registerCommand("));
        assertFalse(pluginSource.contains("LifecycleEvents.COMMANDS"));
        assertTrue(java.util.Arrays.stream(PingAllCommand.class.getInterfaces())
                .anyMatch(type -> type.getName().equals("org.bukkit.command.CommandExecutor")));
        assertTrue(java.util.Arrays.stream(PingAllCommand.class.getInterfaces())
                .anyMatch(type -> type.getName().equals("org.bukkit.command.TabCompleter")));
    }

    @Test
    void consoleIsAllowedToRunCommand() {
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);
        assertTrue(PingAllCommand.isAllowed(console));
    }

    @Test
    void opOrGrantedPlayerIsAllowedToRunCommand() {
        Player player = mock(Player.class);
        when(player.hasPermission(PingAllCommand.PERMISSION)).thenReturn(true);
        assertTrue(PingAllCommand.isAllowed(player));
    }

    @Test
    void regularPlayerIsNotAllowedToRunCommand() {
        Player player = mock(Player.class);
        when(player.hasPermission(PingAllCommand.PERMISSION)).thenReturn(false);
        assertFalse(PingAllCommand.isAllowed(player));
    }

    @Test
    void executeSendsPermissionDeniedMessageWhenUnauthorized() {
        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission(PingAllCommand.PERMISSION)).thenReturn(false);

        assertTrue(command.onCommand(sender, bukkitCommand, "pingall", new String[0]));

        verify(sender).sendMessage(PingFormatter.permissionDeniedMessage());
        verify(sender, never()).sendMessage(PingFormatter.emptyMessage());
    }

    @Test
    void executeSendsUsageWhenExtraArgumentsArePresent() {
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);

        assertTrue(command.onCommand(console, bukkitCommand, "pingall", new String[]{"extra"}));

        verify(console).sendMessage(PingFormatter.usageMessage());
    }

    @Test
    void executeSendsEmptyMessageWhenNobodyIsOnline() {
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getOnlinePlayers).thenReturn(List.of());
            assertTrue(command.onCommand(console, bukkitCommand, "pingall", new String[0]));
        }

        verify(console).sendMessage(PingFormatter.emptyMessage());
    }

    @Test
    void executeSendsFormattedPingListForConsole() {
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);

        Player alex = mock(Player.class);
        when(alex.getName()).thenReturn("Alex");
        when(alex.getPing()).thenReturn(32);
        Player steve = mock(Player.class);
        when(steve.getName()).thenReturn("Steve");
        when(steve.getPing()).thenReturn(180);

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getOnlinePlayers).thenReturn(List.of(steve, alex));
            assertTrue(command.onCommand(console, bukkitCommand, "pingall", new String[0]));
        }

        ArgumentCaptor<Component> captor = ArgumentCaptor.forClass(Component.class);
        verify(console, org.mockito.Mockito.atLeastOnce()).sendMessage(captor.capture());
        List<String> lines = captor.getAllValues().stream().map(PLAIN::serialize).toList();
        assertEquals("======== PingLogs ========", lines.get(0));
        assertEquals("在线玩家: 2  |  平均延迟: 106ms", lines.get(1));
        assertTrue(lines.get(3).startsWith("Alex"));
        assertTrue(lines.get(3).contains("32ms"));
        assertTrue(lines.get(4).startsWith("Steve"));
        assertTrue(lines.get(4).contains("180ms"));
    }

    @Test
    void executeSendsFormattedPingListForAuthorizedPlayer() {
        Player player = mock(Player.class);
        when(player.hasPermission(PingAllCommand.PERMISSION)).thenReturn(true);
        when(player.getName()).thenReturn("Alex");
        when(player.getPing()).thenReturn(40);

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getOnlinePlayers).thenReturn(List.of(player));
            assertTrue(command.onCommand(player, bukkitCommand, "pingall", new String[0]));
        }

        ArgumentCaptor<Component> captor = ArgumentCaptor.forClass(Component.class);
        verify(player, org.mockito.Mockito.atLeastOnce()).sendMessage(captor.capture());
        List<String> lines = captor.getAllValues().stream().map(PLAIN::serialize).toList();
        assertEquals("======== PingLogs ========", lines.get(0));
        assertTrue(lines.stream().anyMatch(line -> line.contains("Alex") && line.contains("40ms")));
        verify(player, never()).sendMessage(PingFormatter.permissionDeniedMessage());
    }

    @Test
    void tabCompleteReturnsEmptyList() {
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);
        assertEquals(List.of(), command.onTabComplete(console, bukkitCommand, "pingall", new String[]{""}));
    }
}
