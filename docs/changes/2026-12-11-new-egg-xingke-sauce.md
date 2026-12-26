# 2026-12-11 · 新蛋、星可酱与星可酱面包

变更 ID 为 `2026-12-11-new-egg-xingke-sauce`，起始提交为 `9ded7aa`。本次目标为 Forge 1.20.1。

## 玩法与资源

- `new_egg` 每组 16 个。手持右键投掷，发射器也能发射。投射物继承原版鸡蛋的碰撞、碎裂粒子与孵鸡逻辑。击中方块或实体时，服务端额外在碰撞位置生成一组 3、4 或 5 个瓜巴，三种数量等概率。普通鸡蛋保留原有行为。新蛋加入 `forge:eggs`，接受该标签的配方可使用新蛋。
- `xingke_sauce` 是管装黄色酱料。1 管星可酱与 1 个原版面包可在任意两个合成格制作 1 个 `xingke_sauce_bread`。食用恢复 4 点饥饿值，增加 8 点饱和度，遵循原版上限。新蛋与星可酱位于创造模式材料栏，面包位于食物与饮品栏。
- 物品和投射物由 `forge/item/{ModItems,NewEggItem}.java`、`forge/entity/{ModEntities,ThrownNewEgg}.java` 注册与实现。发射器行为在公共初始化阶段注册。图标、物品模型和中英文名称在主版本的 `assets/pinkkicore/`，无序合成和配方书解锁在 `data/pinkkicore/`。
- 玩家条目位于 `wiki/tools.md`，合成图及离线手册引用游戏配方。更新记录为 `wiki/changelog.md`。

## 图标

使用内置 ImageGen 为三件物品分别绘制透明像素图，缩放到 32 × 32 并共用到 Wiki。原版面包在配方图中使用 Minecraft 1.20.1 的物品贴图。成品位于 `versions/1.20.1/src/main/resources/assets/pinkkicore/textures/item/`。

| 成品 | 生成提示 |
| --- | --- |
| `new_egg.png` | A pristine slightly oversized upright Minecraft chicken egg, warm ivory creamy shell, bright white crisp specular highlight near upper left, amber-beige shadow. Intact, clean glossy freshness. |
| `xingke_sauce.png` | One single flexible squeeze tube of golden yellow sauce. Slightly diagonal from bottom-left small screw cap to upper right folded crimp, wide sunflower-yellow tube body and lighter cream rectangular marking; looks like a food condiment tube. |
| `xingke_sauce_bread.png` | One single Minecraft-style brown oval crusty bread loaf, long axis from lower left to upper right, with a thick bright golden-yellow condiment zigzag visibly squeezed across its top crust. |

三张图共用的提示为 “Make one simple, chunkily hand-pixeled 16x16-style Minecraft inventory sprite, clear stair-stepped silhouette, restrained pixel clusters, ample separation of shades, dark warm outline. Single centered complete item. Square transparent canvas, no backdrop, shadow cast, letters, external sparkle, or other objects.”

## 验收场景

- 向石墙投出新蛋，再用发射器向生物发射。每次只消耗 1 个，撞击后投射物消失，捡到 3～5 个瓜巴。重复投掷可见幼鸡孵出。投出普通鸡蛋时仅应用原版逻辑。
- 在 2×2 合成栏交换面包和酱料的位置，两次都应产出 1 个星可酱面包。以 10 点饥饿值和 0 点饱和度食用，预期成为 14 点与 8 点。
- 客户端可在物品栏对比新蛋与普通鸡蛋的大小、蛋壳高光，查看投掷和碎裂效果。客户端外观待实机查看。

## 1.20.1 验证结果

- `./scripts/mod.sh 1.20.1 build workbenchProbeJar -PworkbenchProbe --offline`、`python3 scripts/verify-artifact.py 1.20.1` 和 Wiki 离线依赖安装及构建通过。检查了发行包中的手册配方引用、图标路径及三个物品贴图与 Wiki 图片的字节一致性。
- 发行包在独立 Forge 47.4.28 回环服务端通过 `scripts/check-workbench.py`。手投、发射器、方块与实体碰撞均通过。256 次新蛋撞墙覆盖了全部三种掉落量，孵出 46 只幼鸡。两种摆放顺序和实际进食恢复 4/8 均通过，服务端正常退出。结果为 `.local/workbench-tests/1796973239851078000/result.json`。
- `.local/hmcl/deployments/20261211-151435-869399/receipt.json` 为 installed，clean 与 compat 实际安装包都与无头测试 JAR 的 SHA256 一致。两份资源覆盖包及四个测试世界的数据包完成热同步，见 `.local/hmcl/hot-sync/20261211-151451-970218/receipt.json`。

## 移植待办

| 目标 | 状态 | 核对项 |
| --- | --- | --- |
| NeoForge 1.21.1 | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| Forge 1.19.1 | 待适配/验证 | 投射物构造、发射器注册、配方数据和离线手册 |
