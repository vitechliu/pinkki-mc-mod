# 2026-12-10 碎雨相与爪巴

变更 ID 为 `2026-12-10-shattered-rain-and-zhaoba`，起始提交为 `c85e8d9`。目标为 Minecraft 1.20.1 Forge。

## 行为与源码

- `forge/item/GlassShardsLootModifier.java` 读取 Forge 的玻璃和玻璃板方块标签。非精准采集时以 1 个碎玻璃取代玻璃自身的掉落，遮光玻璃也会碎裂。精准采集沿用原掉落。
- `forge/item/RainAndClawEvents.java` 处理玻璃瓶的空气右键和鸡的死亡掉落。雨水要求玩家所在位置实际有降雨，视线命中方块或水源时交还原有交互。鸡的额外爪子以固定 50% 概率掉落一个，受生物掉落游戏规则控制。
- `forge/compat/curios/CuriosIntegration.java` 在粉饰槽装备碎雨相、玩家受到正数最终伤害时发射四枚碎玻璃。四个水平角各自独立抽样，每名佩戴者共用 60 刻冷却。碎片由 `forge/entity/ThrownGlassShard.java` 从佩戴者身高中点发出，每刻水平移动一格。命中首个生物即碎裂，基础伤害为 6 点，造成伤害后施加 100 刻瓜巴 I。方块会阻挡碎片。
- `data/pinkkicore/recipes` 定义两张工作台配方，爪巴也可在随身合成栏制作。获得爪巴时由 `advancements/adventure/zhaoba.json` 解锁「这根本不是瓜巴！」。手册与 Wiki 共用[道具条目](../../wiki/tools.md#zhaoba)、[饰品条目](../../wiki/equipment.md#shattered-rain)和实际配方数据。

## 主版本验收

- 构建命令为 `./scripts/mod.sh 1.20.1 build accessoryProbeJar -PaccessoryProbe --offline`。编译、发行包校验和手册生成通过，JAR 中的五张贴图逐一与 Wiki 相符，两条手册配方均指向实际配方。
- 在已确认 EULA 的项目独立服务端运行 `scripts/check-accessories.py --rain-and-claw --geckolib <GeckoLib JAR>`，追加 `--extra-mod <Curios JAR>` 可验证佩戴效果。两种环境均正常停服。回执分别位于 `.local/accessory-tests/1796907494027865000/result.json` 和 `.local/accessory-tests/1796907465433550000/result.json`。
- 35 种玻璃与玻璃板逐一检查徒手、精准采集掉落。无雨、顶棚、指向墙面、露天接雨、叠瓶及最后一个瓶子的交互通过。1000 次固定种子的鸡掉落事件得到 502 个爪子。两张真实合成配方、错误原木拒绝匹配、库存变更解锁进度均通过。
- Curios 下验证空槽无反击、双饰品总计四枚、水平飞满五格消失、59 刻仍在冷却、60 刻可再次发射。前后排列两头牛时仅首个目标受到 6 点伤害和 100 刻瓜巴 I，撞墙碎裂也通过。
- 项目 49 项 Python 测试、Wiki 离线依赖安装与 VitePress 构建通过。全量饰品探针另有一项既有失败：`CatPursuitChecks` 要求 Specter 注册同名刷怪蛋。该失败与本次专项目标分开记录，见 `.local/accessory-tests/1796907402172798000/result.json`。
- 完整部署回执为 `.local/hmcl/deployments/20261210-205835-401366/receipt.json`。已独立核对 clean、compat 两份安装包与受测发行包 SHA256，均为 `4b43a573b4203972faa6c6ed0db67dc96226e21ffabe02470b6ccd327dd57b9a`。两个实例的资源包和四个测试世界的数据包已同步，回执为 `.local/hmcl/hot-sync/20261210-205919-477524/receipt.json`。
- 客户端人工验收可查看背包图标、受击飞行轨迹与撞击粒子，打开手册查看两张配方，并拾取爪巴查看进度提示。尚未启动图形客户端。

## 移植待办

| 目标 | 状态 | 待核对 |
| --- | --- | --- |
| NeoForge 1.21.1 | 待适配/验证 | 掉落修饰器与玻璃标签、瓶子交互、Curios 受伤事件、实体生成同步及新版配方与进度格式。 |
| Forge 1.19.1 | 待适配/验证 | 玻璃掉落条件、雨水交互、Curios 槽位、投掷伤害与生成包、配方和进度注册。 |
