# 2026-12-10 · 所有生物默认显示头顶名称

变更 ID 为 `2026-12-10-all-mob-names`，开发起点为 `ab10fe9`。目标为 Forge 1.20.1。

## 实现与验收

- `forge/entity/MobNames.java` 在服务端按注册命名空间和 `Mob` 类型处理构造事件。自然生成、指令、刷怪蛋、转化和事件召唤的生物共用同一入口。默认名使用实体翻译组件，显示由原版实体数据同步和名称渲染处理。
- `NamedPathfinderMob` 统一寻路生物的名称存档处理。继承其他原版基类的实体复用同一套读写逻辑。旧无名个体在加载时补名。已有名字保留，也支持命名牌改名、指令改名和显式隐藏。宠物瓜巴龙孵化和读旧档时按实际变种选择名称。
- `scripts/tests/pinkki_probe/PinkkiProbe.java` 遍历注册表，核对新实体名称、无名旧 NBT、带名指令数据、显式隐藏的存取及命名牌交互。另核对六种宠物瓜巴龙的孵化名称与无名旧档，使用原版牛和模组投掷物作范围对照。
- 开发要求写入根目录 `AGENTS.md` 和 `docs/architecture.md`。按需求从 `wiki/bosses.md`、玩家更新记录及手册生成器移除名称说明，保留独立的阵营玩法条目。

## 1.20.1 实际验证

- `./scripts/mod.sh 1.20.1 build pinkkiProbeJar -PpinkkiProbe --offline` 和 `python3 scripts/verify-artifact.py 1.20.1` 通过。检查了发行包内 12 种生物的中英文键和离线手册正文。49 项 Python 回归、`npm ci`（本地缓存）和 `npm run wiki:build` 通过。
- `scripts/check-pinkki.py` 在独立无头服务端通过上述 12 个实体类型、6 个宠物变种的命名检查和粉红妹原有玩法回归。服务端正常停服，结果见 `.local/pinkki-tests/1796898093611902000/result.json`。客户端文字位置及遮挡未实机查看；Wiki 已本地构建，尚未发布。
- `python3 scripts/deploy-local.py` 成功回执为 `.local/hmcl/deployments/20261210-182228-273595/receipt.json`。独立核对 clean、compat 的 JAR、发行包及无头测试结果的 SHA256，均为 `f743c6d55bbc7c24585a4975dd04063cdfcc1c451c6459502798ecc4ec7fe9ec`。
- `python3 scripts/hot-sync.py` 已更新两个实例的资源覆盖及四个测试世界的数据覆盖，回执为 `.local/hmcl/hot-sync/20261210-182244-883144/receipt.json`。

## 移植待办

| 目标 | 状态 | 注意事项 |
| --- | --- | --- |
| 1.21.1 NeoForge | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| 1.19.1 Forge | 待适配/验证 | 核对已注册生物和旧版加载、渲染接口，保留原有命名牌及存档行为。 |
