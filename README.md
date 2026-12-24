# Target Dummy Dependency Fix · NeoForge 26.1.2

从 1.7 起，客户端和服务端都需要安装对应版本的 [HPSlib 1.11.0 或更高版本](https://www.curseforge.com/minecraft/mc-mods/hpslib)。保留 [MmmMmmMmmMmm 原包](https://www.curseforge.com/minecraft/mc-mods/mmmmmmmmmmmm)，用新版补丁替换旧补丁。

## 加载方式

- HPSlib 在 NeoForge 发现模组时核对假人 ID 和入口类。缺少 Moonlight 时，只在内存中将假人的这条依赖改为可选，保留版本范围、加载顺序和适用端。
- 安装了 Moonlight 时保留原检查。补丁依据最终模组列表启用接口适配，其他模组对 Moonlight 的要求仍然有效。
- 启动器若在 Java 启动前预检原包，仍可能提示缺少 Moonlight。

安装 Moonlight 后第一次读取旧补丁的伤害颜色列表时，客户端会将其转换为有序的 TOML 子表。原始配置备份位于 `config/dummmmmmy-client.toml.targetdummy.bak`，已有备份会保留。

## 构建与排查

用 JDK 21 启动 Gradle 8.14，并安装 JDK 25 供工具链编译。然后执行 `./gradlew hpsCompatJar`，原来的 `compatJar` 命令也可用。用 `-PhpslibDir=SDK目录` 指向对应平台的 HPSlib 源码目录或从成品中提取的 `META-INF/hpslib/dependency-bootstrap/` 目录，用 `-PhpslibJar=文件路径` 指向 HPSlib 成品。

安装 `build/libs` 下的完整包。直接运行源码时使用开发副本，验证发现阶段需要完整包和未改动的原模组。在日志中搜索 `dummmmmmy -> moonlight is now optional` 或 `Dependencies already present for dummmmmmy` 可核对实际分支。
