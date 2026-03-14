package cn.momo.command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class Main extends JavaPlugin implements Listener, CommandExecutor {

    private FileConfiguration config;

    @Override
    public void onEnable() {
        // 注册监听器
        getServer().getPluginManager().registerEvents(this, this);
        // 注册命令
        getCommand("moc").setExecutor(this);
        // 加载配置
        loadConfig();
        getLogger().info("MoMoCommand 插件已启用");
    }

    @Override
    public void onDisable() {
        getLogger().info("MoMoCommand 插件已禁用");
    }

    private void loadConfig() {
        File configFile = new File(getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            saveDefaultConfig();
        }
        config = YamlConfiguration.loadConfiguration(configFile);
    }



    @Override
    public void saveDefaultConfig() {
        File configFile = new File(getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            getDataFolder().mkdirs();
            try (FileWriter writer = new FileWriter(configFile)) {
                writer.write("# MoMoCommand 插件配置文件\n");
                writer.write("# 本插件用于在玩家进入服务器时自动执行指定指令\n");
                writer.write("# \n");
                writer.write("# 变量说明：\n");
                writer.write("# %player% - 会被替换为玩家名称\n");
                writer.write("# \n");
                writer.write("# wait命令说明：\n");
                writer.write("# 使用wait <ticks>可以等待指定tick后执行下一个指令\n");
                writer.write("# 例如：wait 20 表示等待20tick（1秒）后执行\n");
                writer.write("# 注意：只支持整数\n");
                writer.write("# \n");
                writer.write("commands:\n");
                writer.write("  - \"give %player% diamond 1\"\n");
                writer.write("  - \"wait 20\"\n");
                writer.write("  - \"say Welcome %player%!\"\n");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("moc")) {
            if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
                if (sender.hasPermission("momocommand.reload")) {
                    loadConfig();
                    sender.sendMessage("MoMoCommand 插件已重载");
                } else {
                    sender.sendMessage("你没有权限执行此命令");
                }
                return true;
            }
        }
        return false;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        List<String> commands = config.getStringList("commands");
        
        // 异步执行命令，避免阻塞主线程
        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            for (String cmd : commands) {
                // 替换命令中的变量
                final String command = cmd.replace("%player%", player.getName());
                
                // 处理wait命令
                if (command.startsWith("wait ")) {
                    try {
                        int ticks = Integer.parseInt(command.split(" ")[1]);
                        // 转换为毫秒，1 tick = 50毫秒
                        Thread.sleep(ticks * 50);
                    } catch (Exception e) {
                        getLogger().warning("无效的wait命令: " + command);
                    }
                } else {
                    // 执行命令（在主线程中执行）
                    Bukkit.getScheduler().runTask(this, () -> {
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
                    });
                    
                    // 等待下一个tick，确保命令按顺序执行
                    try {
                        Thread.sleep(50); // 1 tick
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }
}
