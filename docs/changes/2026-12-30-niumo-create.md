# 2026-12-30 牛魔与机械动力联动深化

- 变更 ID 为 `2026-12-30-niumo-create`，对应饼蛙的 A1。起始提交为 `4c6138f`，本次仅开发 Minecraft 1.20.1 Forge。
- Create 和 Create: Connected 均为可选模组。保留注册 ID，避免移除联动时丢失存档映射。按安装情况控制配方、创造栏、触媒交互、牛魔刀路线和手册内容。
- 无 Create 时保留牛魔刀工作台配方、5 秒蓄力和公共奖励。安装后只从公共表中排除牛魔刀，结构奖励、原版箱追加奖励和瓜巴幸运方块一起生效。牛魔生物掉落、牛魔台手动加工、喷溅药水、普通牛转化与头盔免疫保留。

## 实现位置

构建文件在 `versions/1.20.1/build.gradle`。以下 Java 路径相对 `versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/`，资源路径相对同版本的 `src/main/resources/`。

- `build.gradle` 仅使用 Create 6.0.8 编译接口，不打入发行包。入口 `PinkkiCore.java` 和 `compat/create/NiumoCreate.java` 不引用 Create 类。`pinkkicore.create.mixins.json` 通过可选目标 `compat/create/mixin/FanTypesMixin.java` 使用宿主自身的风处理注册方法，避免分别绑定 0.5 和 6.0 的注册表。
- `compat/create/NiumoFan.java` 读取当前世界的牛魔台配方。气流穿透标签在 `data/create/tags/blocks/fan_transparent.json`，触媒使用 `assets/pinkkicore/models/block/niumo_fan_catalyst.json` 和对应掉落表。参考[空鼓风机触媒的使用方式](https://www.mcmod.cn/item/836335.html)。
- `data/pinkkicore/recipes/create/` 提供 20 张条件配方。`recipes/niumato.json` 与 `advancements/recipes/combat/niumato.json` 使用相反条件。`data/pinkki_core/loot_tables/rewards/pinkki_loot_1.json` 只给牛魔刀条目增加 `pinkkicore:without_create`。
- `item/NiumatoItem.java`、`niumo/{NiumoRod,NiumoCombat,NiumoEffect,LingeringNiumo,AlloySlash,SlashDamage}.java`、`effect/GuabaPotions.java` 负责攻击、持续效果和结算。`data/pinkkicore/damage_type/niumo_flurry.json`、原版伤害类型标签和 `META-INF/accesstransformer.cfg` 配合保存受击间隔。格挡单独处理，避免穿甲标签连带绕过盾牌。
- `client/NiumoArc.java` 在客户端从每帧一个方向粒子消息生成暗红汇聚、扇面预警、角与红眼、交错斩光和终结宽斩。服务端每段仅播一次原有牛魔声音。
- `designs/niumo/` 包含物品绘制源码、触媒 Blockbench 工程、贴图生成与交互预览。触媒采用铜框和 5/8 大小的牛魔台。双语文本与图标随 JAR 发行。
- `wiki/niumo.md`、`wiki/structures.md`、`wiki/changelog.md`、VitePress 导航及配方组件同步。离线手册沿用 Wiki 来源，`scripts/generate-guide.py` 和 `guide/GuideBook.java` 处理安装条件，`client/guide/{GuideScreen,CreateGuide}.java` 使用当前配方绘制加工、序列、四行动力合成和锻造图。

## 验收场景

1. 分别以无 Create、只有 Create、同时有创意传动的环境加载。检查手册搜索和目录、实际配方以及公共奖励。无 Create 时检查原刀 16 伤害、1.6 攻速、1000 耐久与 100 tick 单体斩。安装后仅改为动力合成、80 tick 蓄力和持续牛魔，保留 8 格单体斩。
2. 常温搅拌泥巴和西瓜片得到瓜巴。气流直接穿过牛魔台，12 个瓜巴出 12 个牛魔，10 个金苹果出 1 个附魔金苹果并退回 2 个金苹果。水瓶产物带正确的药水数据。确认加工静音，余料不足时不加工，生熟牛肉不循环。有创意传动时，手持牛魔台右键空触媒，用专用触媒复验气流。
3. 对照对应铁矿粉碎配方的主产物、副产物、经验和时间。粉碎粉红矿熔炼必出 1 锭，洗涤固定 9 粒并有 50% 概率额外产出 1 牛魔粒。常温搅拌牛魔锭、九粒互转、两种板材冲压。粉红板依次安装牛魔元件、小齿轮、瓜巴并冲压，两轮必出构件。动力合成器三列四行中间用构件。超级加热制合金，工作台与动力合成器均能制作模板，复制后锻造升级。
4. 牛魔棒按木棍攻击、击退 X、单件无限耐久，允许 PvP 时可击退玩家。两刀普攻和蓄力命中立即清除正面效果，第 20、40、60 tick 再各清一次。旧瞬间来源不附带该持续效果。
5. 合金刀 24 伤害、1.6 攻速、1500 耐久。蓄力 44 tick，前方 8 格、120° 扇面使用独立的 60% 减速，取消或释放时保留目标原有减速。释放时锁定位置和水平方向，每 2 tick 重新检测一次目标与遮挡，共 20 段，每段 3% 最大生命。墙阻挡减速与斩击，盾牌可挡，伤害遵守 PvP 权限，不排除可攻击的友军、宠物、NPC 或 Boss。
6. 同一轮每个目标只在首次有效伤害时附加持续牛魔。每段恢复无关攻击的受伤间隔，按全体实际损失的生命和吸收累计向上取整，从原刀增量扣耐久。移动、普攻、换手或换槽不取消已释放的斩击，结束无额外冷却。检查中途离场的目标只受到部分伤害，多目标仍只播 20 次声音。

## 1.20.1 验证

环境为 Forge 47.4.28、Temurin 17.0.20.1、GeckoLib 4.4.9。独立发行 JAR 测试使用回环地址、动态端口和 `--nogui`，未启动游戏客户端。所有就绪的 A1 测试均正常停服，启动失败的 4 组未进入世界。下列 31 组使用同一份 0.1.3 发行包。

| Create | 创意传动 | 实测结果 |
| --- | --- | --- |
| 无 | 无 | 原配方、100 tick 蓄力和奖励通过 |
| 0.5.1e、f、g、h、i、j | 无 | 6 组通过 |
| 6.0.1 至 6.0.6、6.0.8 | 无 | 7 组通过 |
| 6.0.0 | 无 | 玩法通过，启动时 11 项 Create 注册表报空 |
| 6.0.7 | 无 | 玩法通过，4 张 Create 的沉浸工程线材配方解析报错 |
| 0.5.1e | 0.0.2 | 启动失败，创意传动 ManualApplicationRecipeMixin 注入失败 |
| 0.5.1f、g | 0.7.4 | 两组玩法及触媒通过，专用服务端加载 AbstractSimiScreen 报错 |
| 0.5.1h、i、j | 0.9.4 | 三组玩法及触媒通过，同上 |
| 6.0.0、6.0.1 | 1.0.0 | 两组启动失败，缺少 Create 的 InventoryIdentifier |
| 6.0.2 | 1.0.0 | 通过 |
| 6.0.3、6.0.4、6.0.5 | 1.1.4 | 3 组通过 |
| 6.0.7 | 1.1.9 | Forge 拒绝启动，实际依赖要求 Create 至少 6.0.8 |
| 6.0.8 | 1.1.9、1.2.4 | 两组通过 |

参考 [Create 发行列表](https://modrinth.com/mod/create/versions?g=1.20.1&l=forge) 和[创意传动配对表](https://modrinth.com/mod/create-connected)。作者将 6.0.6 标为不支持创意传动，本次只测了该版单装。表中 20 组完整通过，7 组虽完成玩法断言但脚本因 ERROR 判失败，另 4 组启动失败。未列出的配对不推断兼容性。

去掉 PinkkiCore、探针和 GeckoLib 后，单装 6.0.0、6.0.7 的两类报错以及 f + 0.7.4、j + 0.9.4 的客户端类报错仍可复现。6.0.0 + 1.0.0 的缺类也可复现。0.5.1e + 0.0.2 在 Forge 47.1.0 和 47.4.28 的对照环境中均注入失败。详见 `.local/a1/control-*/console.log`。

### 命令与证据

- `./scripts/mod.sh 1.20.1 build createProbeJar guideProbeJar galgameProbeJar -PcreateProbe -PguideProbe -PgalgameProbe --offline` 与 `python3 scripts/verify-artifact.py 1.20.1` 通过。日志在 `.local/a1/build-final.log` 和本次部署的 `build.log`。探针独立打包，不进入发行包。
- `python3 scripts/check-guide.py --probe create --geckolib <GeckoLib-JAR>`，按表为每个额外模组分别追加 `--extra-mod <JAR>`。测试源码在 `scripts/tests/create_probe/`。每个正常启动的组合抽取公共奖励 3000 次。已就绪的联动组检查 20 张配方加载、装配轮数、动力合成布局、超级加热、实际锻造、六种牛魔台加工、触媒、攻击和音效计数。使用真实 Create AirCurrent、FanProcessing 及测试气流源。举盾目标佩戴头盔，排除日照烧伤干扰。索引 `.local/a1/results.json` 指向各组 `.local/create-tests/<时间戳>/{result.json,console.log}`。
- `python3 scripts/check-guaba-compat.py` 的 `none,curios` 回归通过，含 Curios 5.14.1、旧牛魔刀、手动加工、掉落和免疫，见 `.local/a1/original.log`。`scripts/check-guide.py` 默认手册探针在无 Create 和 6.0.8 + 1.2.4 均通过，见 `.local/a1/guide-{no,with}.log`。另核对了 15 个 Create JAR 中手册调用的 8 个方法签名。
- `python3 -m unittest scripts.tests.test_guide scripts.tests.test_shared_rewards scripts.tests.test_hot_sync scripts.tests.test_hmcl_deploy` 共 43 项通过。`npm ci --offline --cache .local/npm-cache` 与 `npm run wiki:build` 通过，牛魔页引用的 48 个图片路径均存在。日志在 `.local/a1/{units-final,npm,wiki-resume}.log`。Wiki 未上线。
- `python designs/niumo/validate.py` 通过，离线 WebGL 四视角、旋转和缩放通过，Blockbench 导入 28 个立方体和 128 像素图集。离线编辑器有资源加载异常，未阻止导入。见 `.local/a1/bb-final.log`。
- `python3 scripts/hot-sync.py` 的回执为 `.local/hmcl/hot-sync/20261231-012334-436787/receipt.json`。两套资源包、clean 1 个和 compat 3 个测试世界的数据包均已同步，受管资源、数据逐文件与发行包相同。保留开发覆盖包，未在游戏内启用或重载。
- `python3 scripts/deploy-local.py` 已重新构建、校验和备份，回执 `.local/hmcl/deployments/20261231-012347-089563/receipt.json` 为 `installed`。实读两份安装文件、发行包、无头测试包的 SHA256 均为 `e2026b89c06a4b05dbd186727cadeaf0614c43f861b12b79e3418cd363472838`。两个实例均未加装 Create 或创意传动。

未实机验证完整机械生产线、手册排版、JEI 点击、粒子与声音效果、真实多人权限和性能。探针使用服务端测试玩家与有限目标，未逐种覆盖所有第三方实体或技能。正式裸 JAR 验收前按项目流程移除开发覆盖包。

## 移植注意

需分别确认宿主风处理注册接口、Mixin 目标、Forge 事件、伤害标签与原版盾牌判定、AT 字段、锻造与装配数据格式、粒子注册及手册渲染。保持客户端隔离，先核实对应目标是否有可选宿主。未更新移植检查点。

| 目标 | 状态 | 说明 / 验证证据 |
| --- | --- | --- |
| 1.21.1 NeoForge | 待适配/验证 | 按需核对注册、数据组件、实体事件、配方与对应宿主 |
| 1.19.1 Forge | 待适配/验证 | 按需确认该小版本宿主可用性、伤害系统及旧锻造台差异 |
