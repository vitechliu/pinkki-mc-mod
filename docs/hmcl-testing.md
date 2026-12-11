# 使用 HMCL 测试 PinkkiCore

本文面向 HMCL 3.16.3。日常开发按项目约定做无头验证；用户针对当前任务明确要求实机测试时，可按下文操作真实客户端。

双实例的测试顺序、固定场景、后台启动和异常归因见[真机测试流程](real-client-testing.md)。

## 使用 Computer Use 验证真实客户端

在本机 macOS 上，Computer Use 可以对 Minecraft 的独立窗口截图、点击、右键和发送按键。游戏按钮和物品槽绘制在同一个窗口里，辅助功能树只显示窗口和系统控件。每次切换页面后按当前截图定位，重点检查输入前后玩家能看到的变化。

### 准备一次测试

1. 在项目 `.local/` 下建立本轮专用游戏目录。从目标实例复制 `mods/`、`config/`、`defaultconfigs/`、`options.txt` 和资源包，记录启用状态及每个 JAR 的 SHA256。用新单人世界或指定存档的副本。用同一发行包做多轮对比时保留这份清单。
2. 复用目标实例的 Java、Forge、客户端 JAR、依赖和游戏资源，指定独立的 `--gameDir`。本机样本使用 JDK 17 的 `jpackage` 给 Forge 客户端加独立的 macOS 应用标识，按 HMCL 已解析的类路径启动，使用本地测试身份。这样 Computer Use 可以绑定指定游戏窗口。本次覆盖范围从 Forge 客户端启动开始。
3. 先等渲染线程完成资源加载，再按应用标识连接。首次冷启动时绑定曾超时；检查进程和渲染日志后重连已有窗口即可。确认主菜单和模组详情可见，再进入世界。聊天命令先在输入框核对文字，再按回车；本机样本通过 `typeText` 成功输入。
4. 用游戏命令准备道具和环境，通过玩家通常使用的按键或鼠标完成待验收操作。每个触发动作单独执行，记录预期、实际画面和 F2 截图。退出时保存世界，核对日志中的保存与停机记录，并确认测试进程退出。

### 最小回归用例与实测结果

2026-12-11 在 Apple M5 上使用 Minecraft 1.20.1、Forge 47.4.28、PinkkiCore 0.1.1 和 JEI 15.74.0.228。副本内 14 个模组 JAR 与项目 `compat` 实例逐个哈希一致。本轮在新世界内验证以下步骤。

| 玩家操作 | 实际观察 |
| --- | --- |
| 从主菜单打开 Mod，选择 PinkkiCore | 版本为 0.1.1，Mod ID 为 `pinkkicore`，状态为 `done`。 |
| 执行 `/give @s pinkkicore:guide_book`，选中对应快捷栏，右键 | 显示「瓜巴手册」序章、中文目录、书和瓜巴的合成图标，以及手册产物。 |
| 左键点击序章配方的手册产物 | 两次单独检查均停留在手册，图标显示物品提示。实例设置中 JEI 的鼠标配方键为左键；本例与手册中的操作说明有差异。 |
| 悬停同一产物后按 R，再按 Esc | JEI 显示合成分类 1/1、书和瓜巴及手册产物；Esc 返回手册。 |
| 保存并退出 | 三个维度均保存，客户端记录 `Stopping!` 后进程退出。 |

打开手册时，JEI 两次报告 `Received invalid gui properties`，其中 `GuideScreen` 的面板和屏幕宽高均为 0。日志与点击表现的因果关系待定位。另有 Mantle 读取匠魂铸造配方的报错，本例只验收手册对应的配方。

本机证据目录为 `.local/compat-real-client/20261211/`。`mods.json` 记录发行包指纹，`client-stdout.log` 记录发放道具、JEI 错误和世界保存，`game/screenshots/` 保留模组详情、手持道具、手册和 JEI 四张原图。保留的 `PinkkiCompatSample.app` 可在明确要求复测时重开这份快照；验证新的发行包时另取当前实例快照并核对哈希。

### 扩展到其他玩法

每轮选择一条具体的玩家流程，在同一客户端会话内完成相关用例。手册与工作方块可以核对文字、图标、槽位和操作前后的数量；生物与投掷物可以用命令固定地点和观察方向，分阶段截图。连续动画或声音需要另做短视频或音频采样并检查对应片段。只有出现兼容性差异且需要归因时，再用相同场景与发行包在 clean 副本复测。重复用例多起来后，可以增加本地 MCP 接口来准备场景和收集证据；本轮键鼠、截图和游戏命令已足以执行最小样本。

## 之前的测试流程与下载来源

初始化时分别执行了三类检查：

1. 使用官方 MDK 的 Gradle 工具链编译各目标，对 JAR 内元数据、共享类、加载器入口、Java 字节码版本、MIT 许可证及 SHA256 做校验。
2. 启动三个版本的无头开发服务端，确认 PinkkiCore 加载、世界就绪，然后发送 `stop`，确认保存完成和退出码为 0。
3. 主版本额外测试：把发行 JAR 安装到普通 Forge 独立服务端并完成上述启动/停服检查；曾启动开发客户端，由用户确认 Mods 中存在 PinkkiCore。此为历史验收，不代表以后可以自动启动客户端。

Minecraft 1.20.1 原始客户端和服务端由工具链从 Mojang 官方站点获取，Forge MDK 与安装器从 Forge 官方 Maven 获取。2026-10-22 再次核对本机缓存，结果如下：

| 文件 | 官方下载地址 | 缓存 SHA-1 与版本元数据一致 |
| --- | --- | --- |
| 原始客户端 | [Mojang client.jar](https://piston-data.mojang.com/v1/objects/0c3ec587af28e5a785c0b4a7b8a30f9a8f78f838/client.jar) | 是 |
| 原始服务端 | [Mojang server.jar](https://piston-data.mojang.com/v1/objects/84194a2f286ef7c14ed7ce0090dba59902951553/server.jar) | 是 |
| Forge MDK / 安装器 | [Forge 1.20.1 官方下载页](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html) | 来源为官方 Maven；服务端安装日志包含校验成功记录 |

Gradle 开发环境随后会对原始游戏做映射、补丁和开发运行配置处理。HMCL 测试使用普通加载器和发行 mod JAR，更适合验证其他 mod 兼容性。无需把 Gradle 缓存中的映射 JAR 当成整合包导入 HMCL。

原有测试位置：开发客户端日志位于 `versions/1.20.1/run/client/logs/`；开发服务端日志位于对应版本的 `run/server/logs/`；构建及自动测试摘要位于 `.local/`；普通 Forge 服务端安装测试位于 `.local/package-test/1.20.1/`。

## 项目专用 HMCL 目录

项目专用游戏根目录（将 `<项目根目录>` 替换为本机仓库的绝对路径）：

```text
<项目根目录>/.local/hmcl/.minecraft
```

在 HMCL 中新增并选中这个游戏目录，保留原来其他游戏目录。然后按 [HMCL 官方版本隔离说明](https://docs.hmcl.net/launcher/set-item-details.html)，把项目实例设置为“各实例独立”。它会让 mods、配置、存档和游戏日志分别位于对应版本目录中。

macOS 文件选择框默认隐藏 `.local`。可以按 `Command+Shift+G`，粘贴替换后的完整路径定位，无需修改隐藏文件显示偏好。

建议创建以下两个主版本实例，名称按这里填写，便于辅助脚本定位：

| 实例名称 | 用途 | 安装内容 |
| --- | --- | --- |
| `PinkkiCore-1.20.1-clean` | 确认 PinkkiCore 自身功能 | Minecraft 1.20.1 + Forge 47.4.28 + GeckoLib 4.x（至少 4.4.9）+ PinkkiCore |
| `PinkkiCore-1.20.1-compat` | 与日常 mod 一起测试 | 同上，再加其他 mod 及所需前置 |

通过 HMCL 的新实例安装流程安装 Minecraft 1.20.1，并选择 Forge 47.4.28；也可以从已有实例复制/导入后调整实例名称和隔离设置。若当前安装界面没有相应入口，先保留目录规划，把 HMCL 版本和界面提示提供出来再确定安装路径。

游戏 Java 自定义为项目 JDK 17 的可执行文件（以下为 macOS 路径）：

```text
<项目根目录>/.local/jdk-17/Contents/Home/bin/java
```

创建后，在 HMCL 中使用“打开游戏文件夹”确认实际目录，例如：

```text
.local/hmcl/
├── .minecraft/
│   ├── assets/                         公共游戏资源
│   ├── libraries/                      公共依赖
│   └── versions/
│       ├── PinkkiCore-1.20.1-clean/
│       │   ├── PinkkiCore-1.20.1-clean.json
│       │   ├── mods/
│       │   ├── config/
│       │   ├── saves/
│       │   ├── logs/latest.log
│       │   └── crash-reports/
│       └── PinkkiCore-1.20.1-compat/     同样结构，可安装其他 mod
├── backups/                           同步 mod 前保留的旧 PinkkiCore JAR
├── deployments/                       构建日志、安装回执和文件哈希
├── runtime-cache/                     校验过的前置 mod 原始发行包
├── reports/                           按时间归档的诊断日志与 mod 清单
└── launcher-logs/                     手动保存 HMCL 启动日志或错误报告
```

实际游戏实例由 HMCL 创建，准备脚本不会伪造安装完成的版本目录。上述目录全部在 `.local/` 中，已被 Git 忽略。

账号与启动器全局配置仍由你现有的 HMCL 管理；这个方案集中保存游戏测试文件。启动器在游戏进程创建前就失败时，可能还没有 `latest.log`，需把 HMCL 的“导出游戏日志”结果手动保存到 `launcher-logs/` 或本次报告目录。仅新增游戏目录不能保证 HMCL 自身的全局日志也自动迁移。

## 添加其他 mod 与更新开发产物

第三方 mod 放进 `compat` 实例的 `mods/`，也可以通过 HMCL 的模组管理添加。确认每个 mod 同时支持 **Minecraft 1.20.1 与 Forge**，并安装所需前置；不混用 NeoForge 或 Fabric 文件。详见 [HMCL 官方模组安装文档](https://docs.hmcl.net/launcher/auto-installing.html)。

1.20.1 的 clean 与 compat 实例都需要 GeckoLib。新建独立实例可使用 [GeckoLib 4.8.4 Forge 1.20.1](https://modrinth.com/mod/geckolib/version/aC5KMoNg)；导入整合包时先保留原有满足 `[4.4.9,5)` 的版本，同一实例只留一份。Forge 运行下限为 47.1.0，不能只因构建 SDK 为 47.4.28 就升级整合包。具体包仍按 [兼容策略](geckolib-compatibility.md) 核对。

日常代码修改、重新构建并通过适用检查后，代理默认自动把新 mod 部署到 clean、compat 两个实例，无需再次要求“部署”。须检查本次安装回执及两个实例 JAR 哈希；构建、提供下载链接或仅热同步都不算完成。纯文档/未接入设计稿或用户明确限制部署范围时除外。游戏仍在运行时报告待退出，不自动关闭游戏或覆盖其 JAR；用户退出后继续。

本地部署命令如下；执行前由用户手动退出测试游戏（项目根目录，macOS/Linux，Python 3.11+）：

```bash
# 默认构建并校验 1.20.1，自动安装到 clean 和 compat
python3 scripts/deploy-local.py

# 仅在明确指定单个实例时使用
python3 scripts/deploy-local.py --profile compat
```

以后要求代理“部署”时，默认执行上述命令，把当前发行 JAR 安装进两个实例，不能只构建后就宣称部署完成。不启动 HMCL 或游戏，也不发布 GitHub Release 或部署真实服务端。脚本不安装 Minecraft/Forge；实例未安装、隔离设置不明确、Java 不是 17 或游戏未退出时会停止。

部署先检查实例的 Minecraft/Forge、实际 Java 和独立目录，再构建并校验发行 JAR。缺少 GeckoLib 时自动安装固定的 Forge 1.20.1 / 4.4.9 原始发行包；优先复用经过 SHA512 校验的原始 Gradle 缓存，否则从 Modrinth CDN 下载，固定地址与校验值见 `config/hmcl-runtime.json`。不会安装开发映射 JAR、单独的 MCLib 或可选 JEI。已有满足要求的 GeckoLib 4.x 保留；旧版、重复或无法确认兼容性时停止，交由用户处理，不擅自升级整合包。

旧 PinkkiCore 备份到 `.local/hmcl/backups/`，替换后清除同一 mod ID 的旧 JAR；第三方 mod、配置和存档保留。每次部署的构建日志与安装回执位于 `.local/hmcl/deployments/<时间>/build.log`、`receipt.json`，包括实际 Java、Forge、发行包及安装文件哈希。构建或校验失败不会进入安装；如果安装阶段发生磁盘错误，可能只完成部分实例，检查回执并修复后重试，不视作全部部署成功。部署期间请勿手动启动游戏。

`hmcl-test.py sync` 是仅校验与复制已有 JAR 的低层工具，不构建、不补前置或检查运行状态；日常部署统一使用 `deploy-local.py`。

然后手动从 HMCL 启动所选实例。发行 JAR 替换后需要重启游戏，不能像 IDEA 的 Debug 方法体 HotSwap 那样直接生效。资源包/数据包重载仍取决于具体修改内容。

只改贴图、模型、语言或已有配方数据时，可使用 `python3 scripts/hot-sync.py` 准备受管覆盖包，用户手动重载；数据包同步、移除和日志操作见 [资源热同步](hot-sync.md)。用户已确认两个项目实例的所有世界均为测试世界，默认自动同步全部已有世界的数据包，无需指定世界；不替换 mod JAR。正式 JAR 验收前应移除覆盖包，避免旧资源遮住新包。

建议先在 clean 实例确认，再在 compat 实例重现。增加其他 mod 时分批安装，每批记录名称与版本；涉及游戏内容的测试使用专用测试世界，避免把日常存档当成可反复删 mod 的测试场地。

## 留下可分析的日志

异常发生后先退出游戏，并在再次启动覆盖 `latest.log` 之前归档：

```bash
python3 scripts/hmcl-test.py report 1.20.1 compat \
  --note '复现：进入测试世界后打开背包；预期：正常显示；实际：崩溃'
```

报告目录包含当前 `latest.log`、`debug.log`（如果有）、最近三份崩溃报告、实例根目录的 JVM 崩溃日志（如果有），以及各 mod 文件名和 SHA256 清单。未启动过游戏也可以生成清单，脚本会提示缺少日志。报告是本地目录，不会自动上传。

以后可以直接告诉代理：“分析 `.local/hmcl/reports/<本次目录>`，先只读排查。”报告文件会保留，后续启动不会覆盖；当前原始日志仍留在实例的 `logs/`。

如需把 HMCL 导出的 ZIP 保存下来，可放在同一个报告目录。辅助脚本不会自动读取账号文件、复制存档或打包全部 mod；遇到特定配置问题时再读取与问题相关的配置。

## 扩展到其他 Minecraft 版本

相同目录规则适用于 `PinkkiCore-1.21.1-clean/compat` 和 `PinkkiCore-1.19.1-clean/compat`。1.21.1 安装 NeoForge、选择 JDK 21；1.19.1 安装 Forge、选择 JDK 17，并使用各自版本的第三方 mod。辅助脚本接受对应 Minecraft 版本参数，实例名称保持一致即可。
