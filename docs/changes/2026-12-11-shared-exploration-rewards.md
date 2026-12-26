# 2026-12-11 公共探索奖励

变更 ID 为 `2026-12-11-shared-exploration-rewards`，开发起点为 `08c7242`。Forge 1.20.1 共用一张单抽表 `pinkki_core:rewards/pinkki_loot_1`。每次根据[奖品设计](../design/战利品表.md)的权重抽一项，按该项的数量范围发放。27 项合计权重 416，两种药水使用可饮用的普通基础药水。

| 来源 | 抽取与库存 |
| --- | --- |
| 自家结构奖励箱 | 18 个箱子原有的表 ID 继续有效。每箱等概率抽 3～7 次，各抽独立。固定库存结构（含 p6）不参与。 |
| 瓜巴幸运方块 | 已有 50% 的物品分支调用 `pinkkicore:gameplay/guaba_lucky_block`，默认转抽公共表一次。整合包仍可覆盖此入口。 |
| 原版箱子 | 11 张探索结构表与 16 张村庄表。每次结算原表时有 50% 概率追加一次，沿用该容器的随机数。完整名单在 `common_structure_reward.json`。 |

## 实现与复验

主版本资源目录下的 `data/pinkki_core/loot_tables/` 包含公共表和结构箱入口；`data/pinkkicore/loot_tables/gameplay/` 包含幸运方块入口。Forge 修改器 `forge/structure/AppendLootTableModifier.java` 使用数据指定的子表和原有上下文追加掉落。匹配和几率位于 `data/pinkkicore/loot_modifiers/common_structure_reward.json`，已加入 Forge 全局修改器清单。固定库存与结构模板均沿用原数据。玩家说明来自 Wiki 的世界结构与幸运方块条目，构建时生成离线手册。

- 运行 `scripts/mod.sh 1.20.1 build --offline` 和 `python3 scripts/verify-artifact.py 1.20.1` 校验发行包。运行 `test_shared_rewards.py`、`test_reviewed_structures.py` 和 `test_guide.py` 核对附件、原有模板及手册；`npm ci` 和 `npm run wiki:build` 离线构建通过。
- 独立 Forge 47.4.28 服务端直接结算公共表 4,096 次，每次一项，覆盖 27 种奖品、数量范围与两种药水的 Potion 标签。结构箱入口抽样 512 次，3～7 项的样本数依次为 101、107、103、102、99。幸运方块物品入口 512 次全部一项。此次校验使用实际入口表，未在图形客户端挖掘方块。
- 每张原版目标表使用 48 个种子打开箱子库存，废弃矿井使用箱子矿车。对照组以相同种子调用原表内容。原物品种类、数量和标签一致（藏宝图忽略独立分配的地图编号）。1,296 次命中 675 次，配置概率为 50%。另在未列入的丛林神庙发射器表和末地城表各试 48 次，均无追加。测试服正常保存退出。抽样记录位于本地 `.local/shared-loot/check.log`。

- 两个实例的受管覆盖包已同步，已核对 4 个测试世界的公共表、两个入口和全局修改器数据。本次完整部署因检测到游戏运行而在复制 JAR 前停止。部署回执位于本地 `.local/hmcl/deployments/20261211-192439-868605/receipt.json`。

| 目标 | 状态 | 移植注意 |
| --- | --- | --- |
| 1.21.1 NeoForge | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| 1.19.1 Forge | 待适配/验证 | 复核战利品条件、子表 API 及奖品注册情况。 |
