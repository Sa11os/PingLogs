package dev.pinglogs;

import dev.pinglogs.command.PingAllCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class PingLogsPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        registerCommand(
                "pingall",
                "列出当前所有在线玩家的延迟",
                new PingAllCommand()
        );
        getLogger().info("PingLogs 已启用。使用 /pingall 查看在线玩家延迟。");
    }

    @Override
    public void onDisable() {
        getLogger().info("PingLogs 已卸载。");
    }
}
