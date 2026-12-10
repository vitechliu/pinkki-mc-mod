# PinkkiCore 生物调查报告

截至 2026-12-10，Forge 1.20.1 主版本（PinkkiCore 0.1.1，源码 `a0e09d0`）共注册 **13 个生物类型**，其中 **6 个敌对、6 个中立、1 个特殊**。宠物瓜巴龙的 6 种形态共用 1 个实体 ID，按形态展开后共有 **18 项**。以下记录随包源码和默认数据的行为，生成概率均指相应条件下的一次抽取。

## 生物总表

ID 均省略前缀 `pinkkicore:`。生成栏优先列生存玩法入口。除 Specter 外，其余 12 个注册类型另有创造模式刷怪蛋。各类型也可通过 `/summon pinkkicore:<ID>` 创建，浇愁猫的追击对象和宠物龙的主人取决于生成方式。

| 名称与实体 ID | 阵营 | AI 逻辑 | 生成 | 默认死亡掉落 |
| --- | --- | --- | --- | --- |
| [粉红妹][npc]（`pinkki`） | 中立 | 平时游荡、观察玩家并捡取更好的装备。受击后近战反击，优先追击可见的瓜巴影融。 | 主世界明亮露天地表，与瓜巴影融、饼蛙共享附近数量上限。 | 三选一：70% 瓜巴 1–3、20% 雷霆瓜巴 1–2、10% 粉红锭 1–2。 |
| [瓜巴影融][npc]（`guaba_yingrong`） | 特殊 | 平时捡装备、游荡，对玩家保持中立。挨打后近战反击，是多种模组生物主动追击的对象。 | 主世界明亮露天地表，同粉红妹。 | 三选一：70% 瓜巴 1–3、20% 雷霆瓜巴 1–2、10% 粉红锭 1–2。 |
| [饼蛙][bingwa]（`bingwa`） | 中立 | 水陆活动。优先追击瓜巴影融，遇袭会反击，也会主动追逐原版猫。吐舌蓄力后在约 2.5 格内判定命中，附带牛魔。 | 主世界明亮露天地表，同粉红妹。 | 三选一：70% 瓜巴 1–3、20% 雷霆瓜巴 1–2、10% 粉红锭 1–2。 |
| [牛人][niumo-mob]（`bullman`） | 敌对 | 近战附带牛魔。除瓜巴影融外会反击伤害来源，主动找玩家、村民类和铁傀儡。 | 主世界夜间露天、足够暗且非和平难度；原版普通牛受到牛魔效果也可转化。 | 牛魔 1 个，另有 50% 掉皮革 1 张。 |
| [又菜又爱玩][niumo-mob]（`lao_cai`） | 中立 | 平时游荡，主动针对瓜巴影融。受到有效伤害后追击攻击者，可追溯到投射物的发射者；近战附带牛魔。排除村民、流浪商人和铁傀儡，目标超出 35 格时放弃追击。 | 主世界村庄结构范围内的露天地面。额外通过 1/20 抽取，64 格内须无其他存活的又菜又爱玩。 | 牛魔 1 个，另独立抽取虞美人 1 朵（50%）、喷溅型牛魔药水 1 瓶（20%）。 |
| [牢寒][han]（`yue_tian_han`） | 敌对 | 始终保持幼年僵尸形态。追玩家，以身体接触造成伤害，同一玩家命中间隔至少 1 秒。可偷窃、缴械；对瓜巴影融可用普通近战。 | 下界群系单只自然刷新，权重 1，遵循原版怪物刷出条件。 | 串子 1–3 个；若身上存有赃物，死亡时另掉回该物品 1 件。 |
| [朱罗纪瓜巴龙][dragon]（`guaba_dragon`） | 敌对 | 主动追玩家、遇袭反击，也针对瓜巴影融。贴近时咬击，距目标 3–6 格且视线畅通时可蓄力喷火。火流会伤及路径上的其他有效目标，野生同类免受该吐息伤害。 | 非和平难度，下界群系或主世界恶地单只自然刷新，权重 6。恶地另需满足黑暗判定。 | 瓜巴龙蛋 1–2 枚，可孵出普通宠物龙。 |
| [瓜巴龙及其宠物变种][pet]（`pet_guaba_dragon`） | 中立 | 认主后跟随。除默感变种外，协助主人攻击或反击，用咬击和仅伤锁定目标的吐息作战；排除玩家、盟友、同主宠物。各形态差异见下表。 | 用对应龙蛋点坚固方块顶面，有足够净空时立即生成并认主。普通刷怪蛋生成无主普通龙；无自然刷新或繁殖入口。 | 六种形态均使用空战利品表。 |
| [张小弟][sword]（`little_zhang`） | 敌对 | 在 48 格内搜寻最近可攻击生物，含其他张家。身体接触可同时伤及多个目标，每个目标最多每秒命中一次。基础生命 40、攻击 14。 | 非和平难度，空主手右键石中剑，初次抽取 95%；若抽到张哥但空间不足，会改试张小弟。 | 张哥之爱 1–2 个。 |
| [张哥][sword]（`big_zhang`） | 敌对 | 与张小弟共用索敌和接触攻击。宽高各为其 2 倍，基础生命、攻击、移速均为其 4 倍（生命 160、攻击 56）。 | 石中剑初次抽取 5%，须能容纳张哥。两种体型都放不下时保留石中剑。 | 张哥之爱 4–10 个。 |
| [浇愁猫][cat]（`jiaochou_cat`） | 敌对 | 事件生成时只锁定引来它的凶手，虐猫次数越多，新猫越强。同维度每 20 秒检查一次，超过 5 格尝试传送靠近；凶手死亡后追击结束。普通刷怪蛋生成的个体无目标，挨打也不反击。 | 玩家或 PinkkiCore 生物杀猫后，在凶手附近尝试生成。第 1 次触发率 5%，每次加 5 个百分点，第 20 次起必过概率判定，仍需安全落点。 | 正常死亡掉愁神之泪 1 个；追击结束时直接移除。 |
| [默感][field]（`silence_mo_gan`） | 中立 | 缓慢游荡、环顾、浮水，受击也不反击。周围 15 格内声音逐渐衰减，5 格内完全静音。 | 存活的非旁观玩家位于远古城市、要塞或下界要塞的结构部件内时，按结构定时尝试生成。 | 沉默之核 1–3 个。 |
| [Specter][specter]（`specter`） | 中立 | 交易商人，以活动中心周围 12 格为归巢范围。可交易、游荡、受惊逃跑；虽能选中瓜巴影融，但自身没有执行近战攻击的 AI。 | 主世界原点水平半径 1,000 格内的玩家附近，由服务端定时尝试生成。 | 无模组专属死亡掉落；商品通过交易获得。 |

## 六种宠物瓜巴龙

下表的攻击、生命均以点为单位。普通宠物龙的基础生命为 30、攻击为 4、移速属性为 0.23。各蛋均由使用者亲自孵化，龙不需要再喂食驯服。[龙蛋实现][hatch] · [变种与战斗实现][pet] · [龙蛋配方目录][recipes]

| 游戏内名称 | 龙蛋来源 | 与普通宠物龙相比的行为或属性 |
| --- | --- | --- |
| 瓜巴龙 | 朱罗纪瓜巴龙掉落；鸡蛋与瓜巴也可合成，或在瓜巴工作台加工。 | 跟随、护主，近身咬击或定向火焰吐息。 |
| 粉红瓜巴龙 | 普通龙蛋搭配 8 个粉红锭。 | 生命上限 120，保留咬击和火焰吐息。 |
| 雷霆瓜巴龙 | 普通龙蛋在瓜巴充电桩充能。 | 移速属性 0.69，咬击和吐息都造成雷电伤害。 |
| 云梦瓜巴龙 | 普通龙蛋搭配 8 个云梦，或 8 个瓜巴云梦。 | 移速属性 0.46。目标在 16 格内且位于高处，或可见但地面路径不可达时，可短飞追击并咬击。 |
| 冥梦瓜巴龙 | 普通龙蛋搭配 8 个冥梦，或 8 个瓜巴冥梦。 | 在下界生命上限和攻击均为普通值的 3 倍（90、12），离开下界恢复基础属性。 |
| 默感瓜巴龙 | 普通龙蛋搭配 8 个沉默之核。 | 跟随主人，不咬击、不吐息，也不因主人受伤出战。具有与默感相同的沉默领域。 |

## 阵营怎样影响战斗

**瓜巴影融是唯一的特殊阵营。** 模组会给大多数自有生物添加优先级 0 的目标，让它们寻找视线内的瓜巴影融。瓜巴影融本身、浇愁猫、默感、默感瓜巴龙跳过这一步。实际能否攻击还要看个体 AI：Specter 只有交易、逃跑和移动等动作；战斗型宠物龙需要有效主人；张家的自定义搜索每 10 刻可把目标改为最近的可攻击生物。因此阵营列和 AI 列需要一起看。[阵营判定][factions] · [张家索敌][zhang] · [Specter 行为][specter]

### 命中、饰品与追击

- 饼蛙、牛人和又菜又爱玩的近战对承受伤害后仍存活的目标施加牛魔，清除正面状态。普通牛在空间和转化事件允许时变为牛人，佩戴生效的牛魔头盔可免疫。[近战事件][niumo-combat] · [牛魔与转化][niumo-effect]
- 牢寒成功接触命中且玩家存活时，分别以 20% 尝试从非快捷栏背包偷走 1 件物品、将主手物品 1 件打落在地。每只牢寒同时只保管 1 件赃物。Curios 的反串手镯可阻止这两种效果；装备最爱之人的玩家还会被牢寒和张家排除出可攻击目标。[牢寒][han] · [饰品保护判定][accessory]
- 浇愁猫的计数归凶手所有。原版猫和 `#pinkkicore:cats` 内的生物计入，浇愁猫本身排除。佩戴生效的爱猫之人仍增加计数，但这次不会引来新猫；换维度时追击猫留在原维度。[杀猫事件][cat-event] · [追击 AI][cat]

## 刷新频率与掉落口径

| 机制 | 源码中的判定 |
| --- | --- |
| 群系自然刷新 | 粉红妹、瓜巴影融、饼蛙、牛人、又菜又爱玩和牢寒的刷怪池权重各为 1，朱罗纪瓜巴龙为 6，每组都为 1 只。权重用于同类刷怪池中的相对抽选；亮度、位置、数量限制和后续抽取会继续影响成功率。[群系刷怪配置][spawns] |
| 主世界三种野外生物 | 粉红妹、瓜巴影融、饼蛙每次候选额外以 1/20 放行。要求主世界群系、脚下为可生成动物的方块、露天且位于地表、亮度至少 9。以候选点为中心的 64 格内，这三种生物存活总数须少于 3。此规则同时用于自然刷新与区块初次生成。[野外刷新][wildlife] |
| 两种牛魔系生物 | 牛人与又菜又爱玩都排除区块初次生成。牛人检查夜晚、露天、黑暗和难度；又菜又爱玩检查村庄结构、露天、额外概率与同类间距，没有独立的昼夜条件。[牛魔系刷新][niumo-spawns] |
| 默感的结构事件 | 生物生成及服务端动物生成开启时，每 1,200 刻（约 1 分钟）对有合格玩家的每个结构抽取一次，概率约 2.21%。连续 10 次约 20% 至少通过一次抽取；仍须在同一结构的某个部件内找到安全落点。已探索过的结构也可触发。[默感生成][silence-spawn] |
| Specter 的区域事件 | 开启生物生成时，主世界每 200 刻（约 10 秒）有 1/1,200 的概率进入选址。随机选一名范围内的非旁观玩家，在其 X、Z 各 ±64 格内最多尝试 12 个地表点；落点也须在原点水平半径 1,000 格内，且区块已加载。[Specter 生成][specter-spawn] |

死亡掉落以默认实体战利品表中的物品为准，未计经验。11 张专属表均未配置抢夺加成。粉红妹、瓜巴影融和饼蛙的三个物品共用一次抽取；又菜又爱玩的两个额外掉落分别抽取，可以同时出现。粉红妹与瓜巴影融拾取的装备另走原版装备逻辑，牢寒保存的赃物另走死亡返还逻辑。宠物龙明确使用空表，Specter 则没有随包专属实体表。[实体掉落表][loot] · [人形 NPC 拾取][npc] · [牢寒][han] · [宠物龙][pet]

## 核对范围

本次逐项对照实体注册、中文语言文件、服务端 AI 与事件、群系配置及实体战利品表。主注册类包含 12 种生物及两个投射物，圣天树模块另注册了 Specter。飞散的碎玻璃、投掷状态的瓜巴杂鱼均为投射物；闪电苦力怕刷怪蛋生成带电的原版苦力怕。这三者均不计入 13 种。调查采用源码静态核对，未运行客户端或以实测刷新频率替代代码概率。[主注册表][entities] · [圣天树注册表][sunseed] · [中文名称][lang] · [闪电苦力怕刷怪蛋][creeper]

[entities]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/ModEntities.java
[sunseed]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/sunseed/Sunseed.java
[lang]: ../versions/1.20.1/src/main/resources/assets/pinkkicore/lang/zh_cn.json
[factions]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/MobFactions.java
[zhang]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/ZhangEntity.java
[specter]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/sunseed/Specter.java
[hatch]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/item/GuabaDragonEggItem.java
[pet]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/PetGuabaDragonEntity.java
[recipes]: ../versions/1.20.1/src/main/resources/data/pinkkicore/recipes
[niumo-combat]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/niumo/NiumoCombat.java
[niumo-effect]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/niumo/NiumoEffect.java
[han]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/YueTianHan.java
[accessory]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/galgame/GalgameAccessories.java
[cat-event]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/CatPursuitEvents.java
[cat]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/JiaochouCat.java
[spawns]: ../versions/1.20.1/src/main/resources/data/pinkkicore/forge/biome_modifier
[wildlife]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/WildlifeSpawns.java
[niumo-spawns]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/NiumoSpawns.java
[silence-spawn]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/silence/SilenceMoGanSpawns.java
[specter-spawn]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/sunseed/SunEvents.java
[loot]: ../versions/1.20.1/src/main/resources/data/pinkkicore/loot_tables/entities
[npc]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/HumanoidNpcEntity.java
[creeper]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/item/ChargedCreeperEggItem.java
[bingwa]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/BingwaEntity.java
[niumo-mob]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/NiumoMob.java
[dragon]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/entity/GuabaDragonEntity.java
[sword]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/galgame/SwordInStoneBlock.java
[field]: ../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/silence/SilenceField.java
