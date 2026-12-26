# 槌子蛇与蛇蛇皮

变更 ID 为 `2026-12-11-hammer-snake`。开发起点为 `ebf434e`，目标为 Forge 1.20.1。

## 行为和资源

- [槌子蛇](../../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/HammerSnake.java)追击玩家，生命值 12，移动速度属性 0.34，基础攻击伤害 2。发动咬击后，第 5 游戏刻重新检查目标、距离和视线。成功造成近战伤害才施加中毒 I，共 160 刻。掉落表每次独立以 50% 概率给 1 张蛇蛇皮。首次由玩家击杀时触发「危险!?槌子蛇?」，与掉落结果独立。
- 实体为 `pinkkicore:hammer_snake`。按项目惯例提供创造刷怪蛋，也可使用召唤指令。生成机制留待用户后续补充。继承共用的实体命名、存档及阵营行为。
- [Blockbench 工程、生成器和离线审阅器](../../designs/hammer-snake/README.md)对应发行包的模型、贴图和三个动画。材料纹理和 Wiki 图标同源。[生物](../../wiki/bosses.md#hammer-snake)、[材料](../../wiki/tools.md#snake-skin)及刷怪蛋条目生成离线手册，玩家更新记录同步。蛇蛇皮在 JEI 信息页可查默认掉落来源。
- 注册、客户端渲染和进度资源位于 `versions/1.20.1/src/main/`。进度 JSON 使用 `minecraft:player_killed_entity` 并限定实体类型，图标使用 `pinkkicore:snake_skin`。进度详情仅在游戏进度界面展示。

## 验证

- 无头服务端使用 `scripts/check-accessories.py --hammer-snake --geckolib <本地依赖>`。测试场景覆盖刷怪蛋放置、无名存档补名、改名与隐藏保留、咬合前无伤害、咬合施毒、脱离距离、无玩家条件掉落及实际玩家击杀进度。
- 使用 GeckoLib 4.2.3 解析模型和三个动画；Blockbench 实际导入 12 根骨骼、44 个方块及 128×128 贴图。离线 WebGL 审阅器检查了四个视角、拖动、缩放、播放和时间轴，记录位于 `.local/hammer-snake-review/`。
- `python3 -m unittest discover -s scripts/tests` 通过 51 项，Wiki 本地构建通过。客户端内的最终光照、移动与咬击同步、进度提示和手册排版待游戏内验收。
- 最终发行包通过 `./scripts/mod.sh 1.20.1 build accessoryProbeJar -PaccessoryProbe --offline` 与 `python3 scripts/verify-artifact.py 1.20.1`。专用服务端正常就绪并退出，2,000 次抽样中 993 次掉落 1 张皮。结果在 `.local/accessory-tests/1796961701185160000/result.json`。另跑综合探针时，原有刷怪蛋遍历对小白及 Specter 的标准刷怪蛋假设与当前注册不符；综合探针未全绿。
- 完整部署回执 `.local/hmcl/deployments/20261211-120218-348736/receipt.json` 为 installed。独立核对 clean、compat 安装包、发行包及专用探针受测包，SHA256 均为 `f89dc736bcfb3b507dcea65f2cb6acb6be273a63270e9764447e0776c869cd68`。两实例和四个测试世界的热同步回执为 `.local/hmcl/hot-sync/20261211-120229-700113/receipt.json`。

## 次要目标

| 目标 | 状态 | 移植时核对 |
| --- | --- | --- |
| 1.21.1 NeoForge | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| 1.19.1 Forge | 待适配/验证 | 适配 GeckoLib 3 的控制器和单次咬击同步，并核对进度与实体存档。 |
