# Target Dummy Dependency Fix · NeoForge 26.1.2

保留 MmmMmmMmmMmm 原包，用新版补丁替换旧补丁。其他模组需要 Moonlight 时，仍需安装满足版本要求的 Moonlight。

补丁只在 NeoForge 加载时放宽训练假人对 Moonlight 的依赖。已安装 Moonlight 时，假人使用原版接口。启动器在 Java 启动前读取原包清单时仍可能提示缺少前置。

安装 Moonlight 后第一次读取旧补丁的伤害颜色列表时，客户端会将其转换为有序的 TOML 子表。原始配置备份位于 `config/dummmmmmy-client.toml.targetdummy.bak`，已有备份会保留。

使用 JDK 25 运行 `./gradlew compatJar`，完整安装包位于 `build/libs`。在 `logs/latest.log` 中搜索 `Target Dummy Fix` 可查看依赖处理和配置转换结果。
