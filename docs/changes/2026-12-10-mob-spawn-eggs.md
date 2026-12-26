# 2026-12-10 · 补齐生物刷怪蛋

变更 ID 为 `2026-12-10-mob-spawn-eggs`，开发起点为 `ba06787`。目标为 Forge 1.20.1。

## 行为与位置

- 在 `forge/item/ModItems.java` 注册默感、浇愁猫、牢寒、张小弟、张哥、牛人、又菜又爱玩、宠物瓜巴龙的 Forge 刷怪蛋，加入创造模式刷怪蛋分类。12 个注册生物类型各自对应一枚标准刷怪蛋。宠物瓜巴龙各变种共用一个实体类型，标准蛋生成无主的普通变种，原有各色龙蛋仍负责孵化和认主。
- `forge/entity/JiaochouCat.java` 仅接受自身追击对象作为攻击目标。刷怪蛋生成的个体没有追击对象，受击和重载后仍无仇恨。击杀猫事件沿用原有的追兵登记、属性和清理流程。
- 主版本的 `assets/pinkkicore/models/item/` 和 `lang/` 提供刷怪蛋模型及中英文名。手册和 Wiki 共用 `wiki/tools.md`、`wiki/bosses.md`，玩家更新记录见 `wiki/changelog.md`。

## 验收场景

1. 在独立服务端逐种对地面使用标准刷怪蛋，核对注册 ID 和实际出现的生物类型。
2. 攻击蛋生浇愁猫，尝试给它指定攻击目标，再保存并重载。确认它存活且没有仇恨目标。触发原有虐猫事件，确认追兵仍锁定击杀者并按距离追击。
3. 客户端可在创造模式「刷怪蛋」页检查物品外观、名称及排列。

## 1.20.1 验证

- 运行 `./scripts/mod.sh 1.20.1 build accessoryProbeJar -PaccessoryProbe --offline` 与 `python3 scripts/verify-artifact.py 1.20.1` 成功。比对全部 12 个生物类型的创造标签页登记、发行包内模型、双语名称及手册 ID。49 项 Python 测试及本地 VitePress 构建通过。
- 首次探针使用原版反查接口，查不到已有的饼蛙蛋。改用 Forge 的 `ForgeSpawnEggItem.fromEntityType` 后重新编译探针，`scripts/check-accessories.py` 在独立服务端实际放置全部 12 种生物的蛋。浇愁猫受击、拒绝指定目标、重载后无目标，以及原有追兵的锁定、瞬移、掉落与清理均通过。服务端正常退出，结果见 `.local/accessory-tests/1796895521904878000/result.json`。
- `python3 scripts/deploy-local.py` 回执 `.local/hmcl/deployments/20261210-173905-770609/receipt.json` 为 installed。独立核对 clean、compat 已安装 JAR 和经过无头测试的发行包，SHA256 均为 `3adfc37022ab4f75bdc27a639c7af2ea2a855962f9f674497658b81b8f036ea7`。
- `python3 scripts/hot-sync.py` 已同步两个实例资源包和四个测试世界数据包，回执为 `.local/hmcl/hot-sync/20261210-173928-763741/receipt.json`。客户端外观和物品栏排列待实机查看，Wiki 仅本地构建。

## 次要目标

| 目标 | 状态 | 移植注意 |
| --- | --- | --- |
| 1.21.1 NeoForge | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| 1.19.1 Forge | 待适配/验证 | 核对实体覆盖、刷怪蛋注册及创造标签页的旧版接口。 |
