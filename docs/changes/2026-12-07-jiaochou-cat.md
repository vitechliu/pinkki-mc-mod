# 2026-12-07 · 浇愁猫与爱猫之人

变更 ID 为 `2026-12-07-jiaochou-cat`，开发起点为 `4426fb9`。适用于 Minecraft 1.20.1 / Forge。

## 行为与接入点

- 服务端通过 `forge/entity/CatPursuitEvents.java` 处理击杀。玩家和 PinkkiCore 生物各自累计，每只 +1。玩家计数随 Forge 的玩家持久数据跨重生保留。识别原版 Cat 及其子类，其他模组可用 `pinkkicore:cats` 实体类型标签补充。浇愁猫自身始终排除。
- 每次按新值独立判定，20 点起必定通过概率判定。以目标附近能容纳实体、有坚实落脚处的位置生成。只有成功加入世界才解锁独立进度。佩戴爱猫之人照常累计，跳过刷新。
- `JiaochouCat.java` 将属性快照、目标 UUID 和下次距离检查时间随实体存档。移速以原版猫的移动属性、疾跑状态和 1.33 倍寻路参数为基线，20 点起封顶为 3 倍。最大生命和攻击使用当前服务器的 Minecraft 属性范围。浇愁猫只攻击其目标，不加入瓜巴影融的通用仇恨目标选择。
- `CatPursuits.java` 按维度保存追兵 UUID、目标 UUID 及猫最后所在区块。目标离线或不在本维度时暂停。目标回来后需要时用有时限的区块票唤醒远处原猫。目标死亡时移除对应记录和已加载的猫；未加载的猫下次载入时检查记录。清理不执行死亡掉落、广播或特效。
- 复用原版猫模型层与橘猫纹理 `minecraft:textures/entity/cat/red.png`，死亡时闪白膨胀并在消失处发送爆炸粒子。全服收到「浇愁猫：苦也！」。使用实体掉落表固定生成 1 滴泪，遵守世界掉落规则。橘猫纹路参照[橘色虎斑纹样说明](https://cats.com/orange-tabby-cats)；恶魂之泪形图标根据本机原版 1.20.1 素材着色。
- `ModItems`、可选的 `CuriosIntegration`、`PinkkiTriggers` 与主版本资源分别处理新物品、粉饰属性、进度、配方、模型和语言。泪居中，瓜巴在四边。手册和 Wiki 共用 `wiki/bosses.md`、`wiki/jiaochou-cat.md`，更新记录在 `wiki/changelog.md`。进度沿用 Wiki 简介的一句说明，具体条件在原版进度页查看。

## 验收场景

1. 用独立击杀者测试第 1、10 次的随机阈值两侧和第 20、21 次的必刷。模拟普通原版生物、本模组生物、玩家分别击杀，并检查玩家进度、10/20/30 点属性、旧猫属性、5 格距离和安全落点。
2. 保留一只剩余 2 心的猫，目标退出并重登、跨维度并返回，确认原 UUID、剩余生命和追击关系。异维度目标死亡时，其他目标的追兵不受影响。分别测试重生计数、清理已加载与卸载的猫，以及本模组生物死亡。
3. 用两次独立 JVM 启动同一测试世界，首次将受伤猫留在远处并保存退出。第二次在别处加载原玩家，确认服务器自行唤醒未加载区块中的猫，瞬移后继续攻击。
4. 击杀浇愁猫检查固定掉落、一次死亡台词和粒子，以及旁边的生物和方块。按配方合成饰品，测试背包、粉饰槽、取下及重复装卸；分别使用带 Curios 和不带 Curios 的独立服务端。
5. 客户端手动验收可观察橘猫纹路、奔跑动画、闪白膨胀及爆炸效果。按 L 查看独立进度图标，用手册查看材料、饰品和配方图。

## 1.20.1 验证

- `./scripts/mod.sh 1.20.1 build accessoryProbeJar -PaccessoryProbe --offline` 和 `python3 scripts/verify-artifact.py 1.20.1` 通过。发行 JAR 中已核对配方、粉饰槽、手册条目、双语进度、模型覆盖及三张透明图标；探针类未入包。构建日志在 `.local/jiaochou-build.log`。
- `python3 scripts/check-accessories.py` 使用 GeckoLib 4.4.9、Curios 5.14.1 和 `--check-restart` 完成上述无头场景。实际停服、第二个 JVM 重启、读取原玩家磁盘数据、加载远处原猫并再次造成近战伤害均通过。探针收到了死亡结束时的爆炸粒子包，日志中精确出现一次「浇愁猫：苦也！」。两个进程均正常退出。结果在 `.local/accessory-tests/1796617867876542000/{result,restart-result}.json`。
- `python3 scripts/smoke-server.py 1.20.1` 通过，最终日志 `.local/jiaochou-smoke-final.log` 记录了 mod 加载、服务端就绪和正常停服。首轮开发服冒烟遇到旧测试世界已有的缺失映射 `pinkkicore:chat_terminal`，最终复验未再报告。
- 48 项 Python 测试通过（含 8 项手册测试）。使用本地 npm 缓存执行 `npm ci --offline --cache .local/npm-cache --no-audit --no-fund`，随后 `npm run wiki:build` 通过。客户端视觉表现待手动验收，线上 Wiki 未发布。
- 同一发行包在未安装 Curios 的独立服务端通过击杀、追击、掉落、配方和进度检查，并正常停服。结果在 `.local/accessory-tests/1796617927857627000/result.json`。
- 完整部署回执 `.local/hmcl/deployments/20261207-123243-341497/receipt.json` 为 installed。分别读取 clean、compat 两个实例的 JAR，与受测发行包的 SHA256 均为 `47c2f96c691bf4928b83d42f0c4e5d1c969afb707736aa72d9ee713de2fb685a`。两实例的资源覆盖和各一个测试世界的数据覆盖同步成功，回执为 `.local/hmcl/hot-sync/20261207-123313-109342/receipt.json`。未操作客户端或在线服务端。

## 移植待办

| 目标 | 状态 | 移植注意 |
| --- | --- | --- |
| 1.21.1 NeoForge | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| 1.19.1 Forge | 待适配/验证 | 核对实体死亡及加载事件、寻路落点、属性 API、数据包目录和手册生成。 |
