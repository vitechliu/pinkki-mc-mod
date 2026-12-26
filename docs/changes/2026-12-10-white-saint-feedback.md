# 小白与白圣帝君的音效与疯狂期变色

变更 ID 为 `2026-12-10-white-saint-feedback`，起点为 `564f371`。目标为 Forge 1.20.1。

## 行为和资源

小白每次进入锁血阶段播放一次玻璃扣合声，音调随四句台词逐档下降。零血锁定到期且二形态生成成功时，在原处播放吸气、碎裂、低频冲击组成的变身声。

帝君追击时伴有轻柔的滑行声。疯狂开始时弦音颤动，随后的高速移动伴有短促的掠过声。移动声按实际位移和阶段节奏触发。冲撞只有造成伤害才响，同一只帝君 5 刻内最多播放一次撞击声。范围震波、四段咒音、发炮和炮弹爆炸分别在出招、施咒目标和弹着位置播放。十个声音事件均提供中英文字幕，使用敌对生物音量。

八束线沿用现有骨骼与白色贴图。渲染器只在同步的疯狂状态下按骨骼染色，依据个体 UUID、骨骼名和世界刻从八种颜色取样，各束错开时间，每 12 刻向下一次抽选的颜色平滑过渡。切回常态的下一帧恢复原色。

音效注册与触发位于 `forge/entity/WhiteSaintSounds.java`、`LittleWhiteRat.java`、`WhiteSaintEmperor.java` 和 `WhiteBlast.java`。分束染色位于 `forge/client/WhiteSeriesRenderer.java`。原始合成参数、生成脚本及审阅器在 `designs/white-saint/`。发行资源位于主版本 `assets/pinkkicore/sounds/white_saint/`、`sounds.json` 和两份语言文件。手册和 Wiki 共用 `wiki/white-saint.md`，玩家更新记录位于 `wiki/changelog.md`。

## 验收与 1.20.1 验证

- 使用单次 200 点伤害逐档推进，期间重复攻击并在零血时重载。无头探针实测四次锁血音与一次变身音。连续两轮战斗得到两次疯狂起音、两次群伤、一发炮弹、一次炮弹爆炸和四段咒音，两种移动声均触发。对两个目标同时碰撞，探针核对声音不会按命中数叠加。服务端正常停服，见 `.local/accessory-tests/1796918187595293000/result.json`。
- 离线浏览器对 WebGL 实际读回像素，验证疯狂期同时出现多种色相、拖动时间轴后颜色改变，切回常态后恢复白线。两份源工程经 Blockbench GeckoLib 格式导入并检查骨骼和动作列表。对照图见 `.local/white-saint-feedback/{frenzy-lines,normal-lines}.png`。未启动游戏客户端，游戏内混音、着色与其他客户端效果叠加仍待实机确认。
- `./scripts/mod.sh 1.20.1 build accessoryProbeJar -PaccessoryProbe --offline`、`scripts/verify-artifact.py`、51 项 Python 测试与 VitePress 构建通过。逐个解码十个单声道 44.1 kHz Vorbis 文件，检查起止、峰值、清单、语言键及发行包内资源。试听串位于 `.local/white-saint-feedback/战斗音效试听.wav`，以缩短的间隔展示声音。Wiki 仅本地构建。
- `scripts/deploy-local.py` 完整安装到 clean、compat。核对两份已安装 JAR、发行包及探针所测文件，SHA256 均为 `6932972680bf8cb868640037df168946863828b5a028a3f1e047652c2d88f7b2`。完整部署与热同步回执分别为 `.local/hmcl/deployments/20261210-235715-127466/receipt.json`、`.local/hmcl/hot-sync/20261210-235740-934066/receipt.json`。

## 移植待办

| 目标 | 状态 | 移植时核对 |
| --- | --- | --- |
| 1.21.1 NeoForge | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| 1.19.1 Forge | 待适配/验证 | 核对 SoundEvent 注册及 GeckoLib 3 的逐骨骼着色入口。 |
