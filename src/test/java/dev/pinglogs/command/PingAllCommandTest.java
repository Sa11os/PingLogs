package dev.pinglogs.command;

import dev.pinglogs.ping.PingFormatter;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PingAllCommandTest {

    private final PingAllCommand command = new PingAllCommand();

    @Test
    void pluginYmlDefaultsPermissionToOp() throws IOException {
        try (InputStream input = PingAllCommandTest.class.getClassLoader().getResourceAsStream("plugin.yml")) {
            assertNotNull(input);
            String pluginYml = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(pluginYml.contains("pinglogs.pingall:"));
            assertTrue(pluginYml.contains("default: op"));
            assertFalse(pluginYml.contains("default: true"));
        }
    }

    @Test
    void consoleCanUseCommand() {
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);
        assertTrue(command.canUse(console));
    }

    @Test
    void opOrGrantedPlayerCanUseCommand() {
        Player player = mock(Player.class);
        when(player.hasPermission(PingAllCommand.PERMISSION)).thenReturn(true);
        assertTrue(command.canUse(player));
    }

    @Test
    void regularPlayerCannotUseCommand() {
        Player player = mock(Player.class);
        when(player.hasPermission(PingAllCommand.PERMISSION)).thenReturn(false);
        assertFalse(command.canUse(player));
    }

    @Test
    void executeSendsPermissionDeniedMessageWhenUnauthorized() {
        CommandSourceStack source = mock(CommandSourceStack.class);
        CommandSender sender = mock(CommandSender.class);
        when(source.getSender()).thenReturn(sender);
        when(sender.hasPermission(PingAllCommand.PERMISSION)).thenReturn(false);

        command.execute(source, new String[0]);

        verify(sender).sendMessage(PingFormatter.permissionDeniedMessage());
        verify(sender, never()).sendMessage(PingFormatter.emptyMessage());
    }
}
