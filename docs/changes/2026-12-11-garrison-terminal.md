# 卫戍终端与盟约

变更 ID 为 `2026-12-11-garrison-terminal`，开发起点为 `d135ed2`，目标为 Forge 1.20.1。

## 行为与资源

- 终端与八种盟约位于主版本的 `forge/garrison/`。终端不能堆叠，每台分别用物品 NBT 的 `PinkkiCovenants` 保存八个独立计数，缺失计数按零读取。服务端选择目标并消耗手中整组，上限 999。没有终端会保留盟约并在动作栏提示。
- Curios 为可选依赖。每位玩家最多在实际粉饰槽佩戴一台。存入和快捷键优先选佩戴的终端，再按快捷栏、主背包、副手顺序查找。手持右键打开手中那台的只读菜单。原版菜单数据同步八个计数，打开菜单的按键默认未绑定。客户端入口为 `forge/client/TerminalScreen.java` 与 `TerminalKey.java`。
- 精准、迅捷、灵巧每层增加 0.1% 远程伤害、移速、攻速。远见、奇迹每层各增加 0.1 个百分点的触发概率。远见按致死伤害的玩家来源掉落一个粉红锭，尊重生物战利品规则。奇迹在同次伤害事件翻倍。坚守每层加 1/30 点护甲并服从当前护甲上限。聚合每 200 游戏刻回复层数的十分之一点生命。奥术仅保存和展示。盟约没有新增生存获取途径。
- `wiki/garrison-terminal.md` 与游戏内手册共用正文和实际合成配方。主版本资源包括终端、八种圆圈汉字盟约图标、物品模型、中英文文本、粉饰标签与终端配方。Wiki 的红石火把贴图取自 Minecraft 1.20.1，属于 Mojang。

## 可重复验收

1. 运行 `./scripts/mod.sh 1.20.1 build accessoryProbeJar -PaccessoryProbe --offline` 与 `python3 scripts/verify-artifact.py 1.20.1`。
2. 运行 `python3 scripts/check-accessories.py --garrison --geckolib <本地 GeckoLib JAR> --extra-mod <本地 Curios JAR>`。用真实配方制作终端，装备一台、携带另一台。覆盖 0、1、300、999 层的菜单数据，980 层再加 30、已满后继续消耗、无法重复佩戴、无终端保留道具。检查装备属性更新、卸装和重戴、护甲上限，以及回复间隔和血量上限。
3. 通过固定随机种子分别让近战、箭、投掷物和驯服的狼造成伤害及最后一击，验证精准、奇迹翻倍和远见奖励。保存玩家后正常停服，重新启动同一存档，核对两台终端的独立计数和装备位置。
4. 去掉 `--extra-mod` 重跑，验证无 Curios 时背包终端仍可存入、查看、保存，角色没有装备加成。
5. 客户端验收时，在原生按键设置中绑定“打开卫戍终端”，对比手持备用终端右键与按快捷键的结果，检查八行图标、中文名称和计数。

## 次要目标

| 目标 | 状态 | 移植注意 |
| --- | --- | --- |
| 1.21.1 NeoForge | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| 1.19.1 Forge | 待适配/验证 | 核对旧 Curios 接口、投掷伤害识别、菜单同步、键位及配方格式。 |

## 主版本验证记录

- 发行构建及校验通过，JAR 的 SHA256 为 `fe382f068eb74c1b1bc09f710b7478b01a20636da3c7670bc43b33c4453f2a52`。已检查包内九套模型与贴图、中英文文本、粉饰标签、配方以及生成的手册条目。构建日志为 `.local/garrison-tidy-build.log`。
- 同一发行包在带 Curios 5.14.1 的隔离服务端通过玩法与冷重启验收，记录于 `.local/accessory-tests/1796984233655358000/`。无 Curios 的背包与冷重启验收记录于 `.local/accessory-tests/1796984258673249000/`。两个目录的 `result.json` 和 `restart-result.json` 均为通过，四个服务端进程正常退出。
- 51 项 Python 检查通过。离线安装 npm 依赖和本地 Wiki 构建通过，见 `.local/garrison-tidy-tests.log` 和 `.local/garrison-tidy-wiki.log`。未启动客户端，实际界面和物理按键待验收，Wiki 线上发布状态未核验。
- 完整部署至 clean、compat，两个实例安装的 JAR 与上述发行包 SHA256 一致。本次安装回执为 `.local/hmcl/deployments/20261211-181813-539078/receipt.json`。热同步覆盖两个实例的资源包和四个测试世界的数据包，回执为 `.local/hmcl/hot-sync/20261211-181826-484575/receipt.json`。
