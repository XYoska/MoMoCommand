# MoMoCommand 插件

## 简介

MoMoCommand 是一个 Minecraft 插件，用于在玩家进入服务器时自动执行指定的指令。该插件支持 Bukkit、Paper 和 Folia 等服务器类型(虽然但是只测试了paper及其leaf分支)。

## 功能

- 当玩家进入服务器时自动执行配置的指令
- 支持在指令中使用 `%player%` 变量，会被替换为玩家名称
- 配置文件位于 `plugins/MoMoCommand/config.yml`

## 配置

默认配置文件示例：

```yaml
commands:
  - "give %player% diamond 1"
  - "say Welcome %player%!"
```

你可以在 `commands` 列表中添加任意数量的指令，每条指令都会在玩家加入时执行。

## 安装

1. 下载插件的 JAR 文件
2. 将 JAR 文件放入服务器的 `plugins` 目录
3. 启动服务器，插件会自动生成配置文件
4. 根据需要修改 `plugins/MoMoCommand/config.yml` 文件
5. 重新加载插件或重启服务器以应用更改

## 构建

如果需要从源代码构建插件：

1. 确保安装了 Java 8 或更高版本
2. 确保安装了 Gradle
3. 在项目根目录运行 `gradle build` 命令
4. 构建完成后，插件 JAR 文件会位于 `build/libs` 目录
