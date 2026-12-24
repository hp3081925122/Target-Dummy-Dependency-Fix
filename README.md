# Target Dummy Dependency Fix · Forge 1.20.1

保留 MmmMmmMmmMmm 原包，用新版补丁替换旧补丁。若其他模组需要 Moonlight，仍需安装满足版本要求的 Moonlight。

## 加载方式

- Forge 发现模组时，外层服务识别 `dummmmmmy` 的入口类和强制依赖。缺少 Moonlight 时，只在内存中将这条依赖改为可选，保留版本范围、加载顺序和适用端。原包文件保持不变。
- 游戏层根据 Forge 最终模组列表决定是否启用假人的接口适配。存在真实 Moonlight 时使用原模组的实现。
- 启动器在 Java 启动前自行读取原包时，仍可能提示缺少 Moonlight。补丁从 Forge 的模组发现阶段开始生效。

## 构建与排查

使用 JDK 17 执行 `./gradlew compatJar`。安装 `build/libs` 中的完整包，`build/internal` 下的文件仅供嵌套打包。

在 `logs/latest.log` 中搜索 `Target Dummy Fix`。出现 `dummmmmmy -> moonlight is now optional` 表示已放宽假人的依赖。出现 `Moonlight detected` 表示保留了真实前置。排查缺少前置时，请同时核对 Forge 报错中要求该前置的模组 ID。
