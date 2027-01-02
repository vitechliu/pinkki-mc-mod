# 2027-01-02 卫戍协议二期

变更 ID 为 `2027-01-02-garrison-phase-two`。开发起点为 `f91d1f4`，目标为 Forge 1.20.1。

## 行为与实现

- 主版本 `forge/garrison/` 继续用每台终端的 `PinkkiCovenants` 储存层数，新增 `Active` 子标签按盟约 ID 保存手动选择。空选择也持久化。旧数据首次需要选择时按层数降序、同层按列表顺序补齐。旧坚守仍为坚守，改加最大生命，助力接替原护甲效果。
- 初始 3 个名额，调和 1 层和远见 150 层各加 1。首次存入有空位时激活，扩容不回填。远见、奇迹、投资人、调和、绝技常驻。奥术仍无效果但占名额。保护所有溢出道具，投资人按佩戴终端存入前的层数对整组判定一次，翻倍后再算消耗。
- `forge/client/TerminalScreen.java` 提供单列滚动和固定详情，选中、激活分开显示。菜单按有符号层数同步，客户端发送明确的启用或关闭请求，服务端核验菜单、原物品引用、层数和容量。快捷键通道协议升至 2，联机两端需一起更新。
- `forge/compat/curios/CuriosIntegration.java` 处理速度、护甲和生命上限。突袭和精准先应用绝技，再加协防，最后结算奇迹。协防的防御判定独立于攻击者。仅佩戴的终端生效。无 Curios 可存入及编辑。
- `forge/garrison/mixin/` 与 `pinkkicore.garrison.mixins.json` 在原版图腾检查前判定不屈，玩家记录 200 游戏刻冷却。投资人在村民原版定价后按第一项当前价格计算整件折扣，折扣向下取整，至少付 1 件。关闭交易沿用原版重置。
- 主版本 `assets/pinkkicore/` 新增七套图标、模型及中英文文本。公共表 `data/pinkki_core/loot_tables/rewards/pinkki_loot_1.json` 新增突袭、助力（权重各 10）与不屈、投资人（各 5），各 1～5 个。调和、协防、绝技的获取方式留待后续。手册共享 `wiki/garrison-terminal.md`，玩家记录见 `wiki/changelog.md`。

## 复验

1. 从仓库根运行 `./scripts/mod.sh 1.20.1 build accessoryProbeJar -PaccessoryProbe --offline`，再运行 `python3 scripts/verify-artifact.py 1.20.1`。
2. 运行 `python3 scripts/check-accessories.py --garrison --geckolib <本地 GeckoLib JAR>`，再加 `--extra-mod <本地 Curios JAR>` 复验。探针见 `scripts/tests/accessory_probe/GarrisonChecks.java`。验证旧存档前三项、满位拒绝、扩容留空、已关闭选择冷重启保留、两台终端互不干扰。
3. 带 Curios 时检查 300 层坚守加 6 点但不回血，关闭后截断超限生命。基础伤害 100、突袭 500、绝技 2、协防 1 得 180，奇迹成功为 360。首次致命伤害保留半颗心与图腾，切换终端再受致命伤害消耗图腾。验证交易首项降至 1、第二项不变、关闭还原，989 层精准或奥术翻倍时仅需 5 件。
4. 客户端待验收。手持备用终端右键并对照快捷键打开的佩戴终端，检查滚轮、拖动、绿色背景、常驻锁定、满位提示和手动切换。真实多人环境另查交易和装备同步。

## 次要版本

| 目标 | 状态 | 移植注意 |
| --- | --- | --- |
| 1.21.1 NeoForge | 待适配/验证 | 保留一期 ID，核对物品组件、菜单、属性、伤害与交易注入以及单数战利品目录。 |
| 1.19.1 Forge | 待适配/验证 | 连同一期核对 Curios、菜单同步、伤害来源、图腾与村民方法映射。 |

## 1.20.1 验证结果

- 发行构建、探针构建及 JAR 校验通过。SHA256 为 `54590f95612e2080c5549fbe6698286c6eda8b5a1dab7af9de061bf28987b1aa`。包内检查覆盖 15 种盟约的模型、纹理、中英文名称及详情、手册、12 种掉落和 Mixin 清单。
- 隔离服使用 GeckoLib 4.4.9。带 Curios 5.14.1 的记录为 `.local/accessory-tests/1798885465171342000/`，不带 Curios 的记录为 `.local/accessory-tests/1798885472285198000/`。两组首次运行和冷重启均通过，四次均正常停服。探针在出生保护结束后验证致命伤害，带 Curios 时重启恢复主终端奥术 999 层，备用终端 1 层。
- `python3 -m unittest discover -s scripts/tests` 通过 58 项。执行离线 npm ci 与 `npm run wiki:build` 成功，未发布线上 Wiki。
- `python3 scripts/hot-sync.py` 同步两个实例及四个测试世界，记录为 `.local/hmcl/hot-sync/20270102-182455-782125/receipt.json`。完整部署 `python3 scripts/deploy-local.py` 回执为 `.local/hmcl/deployments/20270102-182517-634209/receipt.json`，状态为 installed，两个安装包均与受测 JAR 哈希一致。保留开发覆盖包，未启动客户端。
