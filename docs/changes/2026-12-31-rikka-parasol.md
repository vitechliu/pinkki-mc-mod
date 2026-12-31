# 2026-12-31 六花的花伞

变更 ID 为 `2026-12-31-rikka-parasol`，对应 C3 定稿。基于 `0671638`，仅开发 Minecraft 1.20.1 Forge。未变更版本号、发布流程或移植检查点。

## 行为和源码

以下 Java 路径以 `versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/` 为基准，数据与资源在同版本 `src/main/resources/` 下。

- `item/ModItems.java`、`item/AccessoryItem.java` 和 `parasol/ParasolItem.java` 注册 `rikka_parasol`、`rikka_parasol_2`、`rikka_parasol_3`。每把上限一件，无耐久。缺少 Curios 仍可合成、获得进度和查看提示。只在 Curios 存在时由 `compat/curios/CuriosIntegration.java` 注册 `ParasolSlot.java`。槽配置、玩家分配和物品标签位于 `data/pinkkicore/curios/` 和 `data/curios/tags/items/`。仅首个非外观「花花花花花花」槽有效，额外增加同名槽也不叠加。
- `data/pinkkicore/recipes/rikka_parasol*.json` 定义三款工作台配方，一级无序，二、三级有序。三级中排为一级、二级、一级。从零需要三把一级和 30 朵花。没有 Boss 掉落或额外门槛。配方书解锁位于 `advancements/recipes/misc/`，独立进度 `advancements/special/rikka_parasol.json` 按三个原版 `recipe_crafted` 条件分别记录，任意顺序全部完成才解锁「！？花花花花花花？！」。
- `PinkkiCore.java`、`parasol/{Parasol,ParasolState,ParasolNetwork}.java` 处理一级输入和三级保护。一级只同步跳跃按键变化，服务端按发送者本人和实际装备校验。空中按住时下降速度上限为每 tick 0.125 格，重置摔落距离，不改上升冲量和外部缓降药水。乘骑、游泳、攀爬、漂浮、创造飞行及滑翔不启用。旁观端开始跟踪时补发按键和剩余开伞时间。
- `build.gradle`、`pinkkicore.parasol.mixins.json` 和 `parasol/mixin/` 在本地跳跃、玩家起飞、持续滑翔三处只替换用于飞行检查的物品栈。二、三级优先于胸甲和鞘翅，沿用原版空中再次按跳跃、滑翔标记、烟花推进和滑翔游戏事件，不写入飞行权限。卸下后下一次飞行判定直接使用真实胸槽，未穿可用鞘翅就停止。免摔和免滑翔撞击逐次按当前佩戴判定，摔落采用原版 `is_fall` 标签，含落在石笋上。
- `curses/Anger.java` 的统一伤害结算点复用已有攻击归属判断和 `data/pinkkicore/tags/damage_type/percentage_health.json`。对非玩家生物的直接攻击分别乘 1.05、1.10、1.20，按命中时的装备计算，覆盖近战、投射物、魔法和归属到玩家的技能。保留忘我界独立血池入口，与已解愤怒的倍率相乘。排除 PvP、宠物代打、反伤及两种牛魔刀蓄力斩。第三方百分比伤害须提供相应标签，未提供玩家归属或完全绕过 Forge 伤害流程的技能无法由此识别。
- 三级在玩家实际扣血后且仍存活时触发。恢复 III 100 tick，抗性提升 III 200 tick。若来自药水跳伤，增益延后至同一次效果遍历结束再加入。角色 `PlayerPersisted` 中的 `pinkkicore:rikka_ready` 记录世界时间加 400 tick，换伞不能刷新。另用角色数据 `pinkkicore:rikka_protected` 保存 20 tick 期限，最高优先级监听 `LivingAttackEvent`，独立于普通受击间隔和药水。虚空和强制死亡不受保护。牛魔可清除两项增益，已触发的无敌不受影响。
- `client/{ClientEvents,ParasolRenderer}.java` 和 `parasol/mixin/client/LocalFlightMixin.java` 处理客户端。仅缓降、滑翔或保护触发后展示，第一人称隐藏自身伞体，滑翔中只显示一把。原创图标、槽图标、柄与花瓣模型、双语文本在 `assets/pinkkicore/`。[设计源和编辑工程](../../designs/rikka-parasol/README.md)与[可旋转审阅页](../../designs/rikka-parasol/review.html)共用模型和动画关键帧。
- [武器与饰品](../../wiki/equipment.md#rikka-parasol)、侧栏、[玩家更新记录](../../wiki/changelog.md)与 `scripts/generate-guide.py` 同步。手册读取实际配方，Wiki 直接导入配方，原版花材图标仅用于 Wiki，按本地 1.20.1 物品模型取图，遵循 [Wiki 素材约定](../wiki.md)。进度条件只在游戏进度界面展示。

## 半透明冰晶造型

按三张补充参考图重做了三把伞的立体轮廓与图标。一级为浅青六枝雪花、细柄和小菱坠，二级为银蓝扇翼、星冠蓝晶和弯钩柄，三级为交叠的靛紫镂空骨架与长短晶坠。图中遮挡部分沿六向对称补全。玩法、配方和进度不变。

- `designs/rikka-parasol/generate.py` 生成三个可编辑工程、离线预览、游戏资源和 Wiki 图标。主版本 `assets/pinkkicore/models/parasol/` 存放六组 JSON 和 OBJ、三份 MTL，使用 Forge 自带加载器。`textures/item/rikka_parasol*_silk.png` 为 128×128 RGBA 图集。主晶片使用 99、125、132、162 四档 alpha，独立金属伞骨与切边更加实。背包与 Wiki 图标同步为 64×64。
- `client/ParasolRenderer.java` 使用 `Sheets.translucentItemSheet()`，伞杆向肩外倾斜 18°。三级 30 tick 绽放沿用原节奏，花蕾收拢角从 52° 调为 41°，避免长坠穿过中轴。生成器检查收拢间距。`scripts/verify-artifact.py` 校验模型、材质及资源引用。手册与 Wiki 补充第三人称和旁观者可见的说明。

## 验收场景

1. 工作台取出三款产物，交换一级花材顺序、换错高级花材、只预览、直接给物品、逆序和重复合成，核对两名玩家的独立进度。试放普通粉饰、第二把伞。移除 Curios 后检查正常启动、合成和提示。
2. 一级在地面跳起，按住跳跃下落、松开、叠加原版缓降再松开。二、三级在空中再次按跳跃，穿胸甲和鞘翅分别滑翔并使用火箭。检查地面、漂浮、创造飞行、鞘翅耐久、换伞、空中取下后可用与损坏的鞘翅、非滑翔时摔落和撞墙。
3. 对动物、中立生物、Boss 和玩家分别测试近战、箭、直接魔法、宠物和百分比斩击。普通目标实际扣血只应放大一次。三级测试全额吸收、盾牌、真实受伤、致命伤、持续伤害、牛魔清除、换伞、连续斩击、虚空及强制死亡。第 19/20 tick 和第 399/400 tick 分别检查保护与冷却边界。
4. 客户端待验收时可用两名玩家核对自定义跳跃键、第一人称遮挡、旁观者视角与中途进入跟踪范围、滑翔受击单伞、图标与手册翻页。在亮天空和暗墙前分别检查冰晶透光、内外面、伞杆与头部间距、弯柄方向和收伞长坠。正式裸 JAR 验收前用 `python3 scripts/hot-sync.py remove` 移除受管覆盖包。

## 1.20.1 验证

Forge 47.4.28、JDK 17.0.20.1、GeckoLib 4.4.9。运行 `./scripts/mod.sh 1.20.1 build accessoryProbeJar guideProbeJar createProbeJar -PaccessoryProbe -PguideProbe -PcreateProbe --offline` 及 `python3 scripts/verify-artifact.py 1.20.1` 通过。校验覆盖混入清单、服务端隔离、槽、配方、双语、贴图和模型。详见 `.local/c3-ice/build.log`、`verify.log`。

发行包行为检查使用 `scripts/check-accessories.py` 和 `scripts/check-guide.py`，以 `--geckolib`、`--extra-mod` 指向对应本地依赖。六次独立回环地址、动态端口、`--nogui` 测试均就绪、断言通过、正常停服并以 0 退出。每个目录有 `result.json` 与 `console.log`。

| 组合 | 结果 | 证据目录 |
| --- | --- | --- |
| 无 Curios | 加载、合成、进度、无佩戴效果通过 | `.local/accessory-tests/1798700264678779000/` |
| Curios 5.3.5 | 槽、运动、伤害与保护通过 | `.local/accessory-tests/1798700313447286000/` |
| Curios 5.14.1 | 同上，含 45 tick 鞘翅零损耗、卸下后继续 21 tick 正常损耗、真实中毒跳伤 | `.local/accessory-tests/1798700290524651000/` |
| Curios 5.14.1、Create 6.0.8 | 实际合金刀 20 段，首段受伤，9 段拦截，后 10 段受伤。B1 回归通过 | `.local/accessory-tests/1798700264678778000/` |
| 手册 | 注册、使用、搜索和三条真实配方通过 | `.local/guide-tests/1798700290524610000/` |
| A1 回归 | `--probe create` 加载 Curios 和 Create，加工、斩击、盾牌和 PvP 通过 | `.local/create-tests/1798700313447430000/` |

- 初次合金刀探针将玩家放在未参与范围查询的远端区块。改用已加载区块并断言范围内能找到目标，随后通过。新增探针位于 `scripts/tests/accessory_probe/ParasolChecks.java`，只打入测试包。
- `.local/c3-ice/units.log` 记录 41 项主版本手册、奖励、同步与部署脚本测试通过。执行 `npm ci --offline --cache .local/npm-cache`、`npm run wiki:build` 通过，既有 mcfunction 高亮回退为文本。产物逐格核验三张九宫格、数量、图片和 18 种 30 朵花的总成本，见 `.local/c3-ice/wiki-check.log`。Wiki 未上线。
- 用仅从 JAR 提供资源的测试替身代替客户端入口，调用 Forge 47.4.28 的 `ObjLoader.read`，六个部件和对应材质均解析通过，见 `.local/c3-ice/obj.log`。对比发行包、预览与编辑工程的顶点、面、UV、贴图、透明度和关键帧，见 `.local/c3-ice/meshes.log`。该检查未运行游戏渲染管线。
- 设计生成器 `--check`、无头浏览器六视角、三种背景、旋转缩放、播放暂停、时间轴及 Blockbench 三个工程导入通过。离线编辑器存在附加网络请求异常，模型和贴图均已显示，详见 `.local/c3-ice/review.log` 和截图。没有启动 Minecraft 图形客户端，未实测按键、渲染、多人延迟、第三方飞行模组和全部第三方伤害。
- `python3 scripts/hot-sync.py` 回执 `.local/hmcl/hot-sync/20261231-145904-312777/receipt.json` 为 ok，两个实例资源包各 459 个文件，clean 一个世界与 compat 三个世界数据包各 449 个文件，均与 JAR 一致，不计覆盖包元数据。保留开发覆盖包，未代为启用或重载。
- `python3 scripts/deploy-local.py` 本次回执 `.local/hmcl/deployments/20261231-145915-431268/receipt.json` 为 installed。重新读取发行包、六次测试包和 clean、compat 的安装文件，SHA256 均为 `e6f0e5881b317783f22b1cb6734d721aebecf2b1aa83d6607291c00166f66fd9`，见 `.local/c3-ice/install.log`。

## 移植注意

| 目标 | 状态 | 说明 |
| --- | --- | --- |
| 1.21.1 NeoForge | 待适配/验证 | 复核饰品接口、飞行检查、伤害阶段、网络载荷、物品组件、OBJ 加载和半透明渲染 |
| 1.19.1 Forge | 待适配/验证 | 复核原版合成触发器、伤害标签、按键与飞行入口、粒子、OBJ 材质、半透明渲染和混入映射 |
