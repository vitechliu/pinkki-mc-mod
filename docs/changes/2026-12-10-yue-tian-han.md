# 牢寒、串子与反串手镯

变更 ID 为 `2026-12-10-yue-tian-han`，起点为 `45fea02`。主版本为 Forge 1.20.1。

## 行为与资源

- `forge/entity/YueTianHan.java` 继承原版 Zombie，固定幼年状态。玩家接触伤害由服务端统一判定，每只牢寒对每名玩家有 20 游戏刻冷却。使用下界群系标签，生成权重为 1，每组 1 只。普通死亡掉落表给出 1–3 个串子。
- 成功命中后分别以 1/5 概率判定偷窃与缴械。偷窃从玩家主背包 27 格的非空格中等概率选择一个并取走 1 件。偷成后要求实体持久化，完整物品栈写入实体 NBT 的 StolenItem。死亡时随装备掉落返还失物。缴械在玩家脚边生成 1 件主手掉落物，每次成功判定均可触发。
- `forge/compat/curios/CuriosIntegration.java` 检查实际装备栏。Curios 可选依赖已加载时，复用标准 bracelet 槽型并为玩家启用默认 1 格；粉饰槽仍有 4 格。手镯在上述任意装备格内时阻止两种物品效果，接触伤害照常。中央 1 个串子加四边的粉红锭制作 1 个手镯。
- `forge/advancement/PinkkiTriggers.java` 在物品实际转移后发出进度触发，进度以牢寒头部为图标。客户端复用 ZombieRenderer，换用红色恶魔贴图。模型源工程、可旋转预览与像素图生成器在 `designs/yue-tian-han/`。资源及注册均在 1.20.1 适配层。
- `wiki/yue-tian-han.md` 为 Wiki 和手册的共同来源。串子归入道具章节；合成图使用实际配方。具体成就仍由游戏进度界面展示。

## 验收场景

1. 两名玩家同时碰到同一只牢寒，各自受伤；19 刻后再次碰撞仍在冷却中，第 20 刻可以再次命中。
2. 主手、快捷栏另一格与背包内各放一组物品。检查同一击可以取走 1 个背包物品并打落 1 个主手物品，剩余数量正确。已偷成的牢寒可继续缴械。空主手、空背包不会误发进度。
3. 两位玩家分别只被缴械、只被偷窃，均获得独立进度。让牢寒偷走改名、带附魔和耐久损耗的工具，保存、停服、重启，击杀原 UUID 的牢寒后应得到原工具及 1–3 个串子。
4. 在两种饰品槽中分别验证配方成品、装备免疫、接触伤害与进度；摘下或仅携带在快捷栏时仍可受影响。客户端可在下界观察生成、皮肤和声音，在进度界面查看图标。

## 次要目标

| 目标 | 状态 | 适配注意 |
| --- | --- | --- |
| 1.21.1 NeoForge | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| 1.19.1 Forge | 待适配/验证 | 核对 Zombie AI、实体/属性注册、槽位注册和进度触发 API。 |

## 主版本验证记录

- 运行 `./scripts/mod.sh 1.20.1 build accessoryProbeJar -PaccessoryProbe --offline`、`python3 scripts/verify-artifact.py 1.20.1` 进行构建与校验。另核对发行 JAR 内的下界生成表、进度与图标覆盖、两件物品的贴图及生成的离线手册。首轮常规开发服冒烟因 ForgeGradle 获取元数据超时而编译失败，使用本地缓存重试后通过，服务端正常停服（`.local/laohan-smoke-offline.log`）。
- 发行服测试使用 `scripts/check-accessories.py` 和 `scripts/tests/accessory_probe/YueTianHanChecks.java`。安装 Curios 5.14.1 时验证了双人碰撞、冷却、同击双效果、偷窃上限、主手和快捷栏数量、双槽免疫、配方及两条成就触发路径。两次独立启动同一测试世界，击杀原 UUID 的牢寒后只掉落一件匹配原耐久、名称与附魔的工具，并掉落 1–3 个串子。初次完整测试在 `.local/accessory-tests/1796884004575691000/`，未装 Curios 的独立检查在 `.local/accessory-tests/1796884080939253000/`。
- 49 项 Python 测试通过。`npm ci --offline --cache .local/npm-cache --no-audit --no-fund` 与 `npm run wiki:build` 通过。已在浏览器检查带贴图的六部件模型、五个预设视角、拖动和滚轮缩放，离线 Blockbench 可打开工程；截图见 `.local/laohan-review/`。客户端画面、实际音效以及游玩中遭遇牢寒的频率待实机观察。Wiki 仅在本地构建。
- 完整部署回执为 `.local/hmcl/deployments/20261210-142804-597581/receipt.json`。核对 clean、compat 中的 JAR 与本次发行文件，SHA256 均为 `95eb248876142bb23d6bcde5644529e8b4af33375b5f0e78cd107b193f1bb18d`。热同步回执 `.local/hmcl/hot-sync/20261210-142835-157838/receipt.json` 覆盖两个实例资源包及四个测试世界的数据包。
- 对已安装版本另行运行完整的重启探针。首次复验的玩法断言通过，但离线服请求 Mojang 公钥超时导致日志检查失败；复跑后 `.local/accessory-tests/1796884195570474000/{result,restart-result}.json` 均为 passed，两个进程正常退出，记录的哈希与两个实例一致。
