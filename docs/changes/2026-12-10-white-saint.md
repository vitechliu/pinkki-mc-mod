# 小白与白圣帝君

变更 ID 为 `2026-12-10-white-saint`，起点为 `821943e`。目标为 Forge 1.20.1。

## 玩法与实现

- `forge/item/GuabaSourceItem.java` 在地面上方空间足够时召唤小白，生存模式成功消耗道具。瓜巴之源有序合成使用四角瓜巴、四边粉红锭和中心白色羊毛。
- `forge/entity/LittleWhiteRat.java` 在实际扣血时截住 75、50、25、0 四档，阻止超额伤害跳档。向同维度 64 格内的玩家发送对应本地化台词，存储已说的台词档数和剩余锁血时间。第四档以实际 0 点生命维持到锁血结束，再在原坐标替换成帝君。转形爆炸半径采用 5 格，中心伤害为 20 点。
- `WhiteSaintEmperor.java` 管理 800 刻的双轮循环、32 格索敌、悬浮追击、随机冲撞、范围攻击和定向四连减益。疯狂状态、逐目标碰撞冷却与尚在进行的减益连招可随实体恢复。客户端按同步状态控制粒子与动画。
- `WhiteCannonball.java` 独立飞行，`WhiteBlast.java` 按爆点到生物碰撞箱的距离结算爆炸伤害。炮弹半径 3 格、中心伤害 10 点，受波及目标获得中毒 II 和凋零 II 各 200 刻。两种爆炸均保留地形。
- 主版本 `data/pinkkicore/` 提供配方、5–11 个瓜巴之魂的掉落表及玩家击杀进度。主线 4-4 与石中剑进度共用 `adventure/thunder_guaba` 父节点。两种形态沿用本地化头顶名称和存档可见性规则。
- `designs/white-saint/` 包含两份 Blockbench 工程、模型与图标生成器及离线审阅页。主版本几何、动画和贴图位于 `assets/pinkkicore/`。玩家条目由 `wiki/white-saint.md` 同步生成手册，并在道具、生物两章提供入口。瓜巴之魂也可在 JEI 查看掉落来源。

## 验收与结果

- 执行 `./scripts/mod.sh 1.20.1 build accessoryProbeJar -PaccessoryProbe --offline` 和 `python3 scripts/verify-artifact.py 1.20.1` 成功。最终发行包 SHA256 为 `34981b5b860181017ac04e58839f6f520064e3f272b5218f86e14b77796f7d3f`。
- 独立回环无头发行服在 GeckoLib 4.2.3 下运行 `scripts/check-accessories.py --white-saint --geckolib <本地依赖路径>`，正常停服。结果为 `.local/accessory-tests/1796915063332367000/result.json`。探针实际检查合成格、成功召唤才消耗、每次 200 点伤害只进一档、第 99 刻的无敌、最终 0 血 NBT 读回、一次转形及近处爆炸伤害。
- 同一探针驱动完整 800 刻战斗循环，检查追击与悬浮、范围伤害边界、奇数轮发炮、偶数轮依次附加四项 600 刻减益、疯狂期免伤和旧炮弹命中。分别检查爆心附近、边缘、范围外的目标与玻璃方块，两个目标的碰撞伤害及 19/20 刻边界，最终掉落和玩家击杀进度。
- 49 项 Python 测试通过。运行 `npm ci --offline --cache .local/npm-cache --no-audit --no-fund` 与 `npm run wiki:build` 成功。已从发行 JAR 读取两种语言的四句台词、四个手册条目和实际合成配方引用。Wiki 仅本地构建。
- GeckoLib 4.2.3 解析小白的 7 根骨骼、6 个方块与帝君的 9 根骨骼、144 段白线和两段循环动画。在 Blockbench 视口发现初稿的若干线段断开，按运行库的旋转方向校正，重新检查全部接头和关键帧。浏览器审阅页通过模型切换、四种视角、拖动、缩放、时间轴和播放检查。证据位于 `.local/white-review/`。游戏内渲染、粒子密度和实战手感待客户端验收。
- 完整部署脚本在替换 JAR 前检测到游戏仍在运行，clean、compat 均待退出游戏后完整安装。回执为 `.local/hmcl/deployments/20261210-230454-745090/receipt.json`。热同步回执 `.local/hmcl/hot-sync/20261210-230506-806636/receipt.json` 覆盖两个实例资源包和四个测试世界的数据包。

## 次要目标

| 目标 | 状态 | 移植时核对 |
| --- | --- | --- |
| 1.21.1 NeoForge | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| 1.19.1 Forge | 待适配/验证 | 伤害来源、投射物生成包、GeckoLib 3 动画与渲染、配方及进度注册。 |
