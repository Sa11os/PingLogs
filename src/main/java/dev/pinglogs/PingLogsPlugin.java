package dev.pinglogs;

import dev.pinglogs.command.PingAllCommand;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class PingLogsPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        PluginCommand command = getCommand("pingall");
        if (command == null) {
            getLogger().severe("未能注册 /pingall：请确认 plugin.yml 中声明了 commands.pingall。");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        PingAllCommand executor = new PingAllCommand();
        command.setExecutor(executor);
        command.setTabCompleter(executor);
        getLogger().info("PingLogs 已启用。使用 /pingall 查看在线玩家延迟。");
    }

    @Override
    public void onDisable() {
        getLogger().info("PingLogs 已卸载。");
    }
}
