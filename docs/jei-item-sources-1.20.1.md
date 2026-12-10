# PinkkiCore 物品获取与 JEI 来源盘点

本文保留改动前的盘点，以下数量对应原始快照。牛魔台、生物掉落、作物收获、环境采集与梦材料的后续补充见[实现与验证记录](changes/2026-12-10-jei-item-sources.md)。

2026-12-10，Forge 1.20.1，PinkkiCore 0.1.1，源码快照 `a0e09d0`。82 个物品 ID 中，19 个有明确获取途径却没有对应的 JEI 来源页，12 个已有页面但遗漏了获取途径，39 个已有对应展示，12 个只查到创造获取。喷溅型牛魔药水使用原版物品 ID，另计一项明确缺口。

按玩家对产物按 **R** 查获取途径的方向盘点。按 **U** 查到用途、作为机器图标、出现在物品列表或手册里，均不足以解释物品从哪来。可查来源按模组默认数据、JEI 标准分类及 PinkkiCore 注册的输出槽判断。普通方块放下后再挖回、找回失物等不产生新物品的操作不单列。统计针对源码，未在图形客户端逐项验收，第三方掉落查询插件及整合包改方另计。

物品注册分布为主注册表 57 个、粉红矿系列 7 个、圣种系列 15 个、独立注册的瓜巴工作台、充电桩和牛魔台各 1 个。下表 ID 均省略 `pinkkicore:`。两种树的原木、去皮原木和叶块，以及两种矿石均按可持有的方块物品计入；作物方块通过瓜巴种子持有。[主注册表](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/item/ModItems.java) · [矿物注册](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/ore/PinkOreContent.java) · [圣种注册](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/sunseed/Sunseed.java)

## 最值得补的来源

1. **牛魔台加工。** 牛魔台方块本身有合成页，加工类型却没有 JEI 分类。现有插件对牛魔台只登记了界面占用区域。一个从配方管理器读取数据的加工分类即可展示全部六条：水瓶 → 喷溅型牛魔药水、瓜巴 → 牛魔、旮旯之魂 → 魔人之魂、生肉标签 → 生牛肉、熟肉标签 → 牛排、8 金苹果 → 1 附魔金苹果。应保留输入数量、标签可选项与药水 NBT，才能在正确药水上反查。[六条配方](../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/niumo_table/) · [JEI 注册](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/client/jei/GuabaJeiPlugin.java)
2. **生物掉落与环境交互。** 张哥之爱、沉默之核、串子、愁神之泪、爪子都卡在击杀来源；碎玻璃和雨水则卡在碎雨相的两种原料。可分别展示生物、数量与概率，以及采集工具和天气条件。云梦、冥梦虽已出现在投鱼页，真正可稳定复现的睡眠条件更值得单独展示。[实体掉落表](../versions/1.20.1/src/main/resources/data/pinkkicore/loot_tables/entities/) · [雨水与爪子事件](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/item/RainAndClawEvents.java) · [碎玻璃](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/item/GlassShardsLootModifier.java) · [睡眠奖励](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/dream/DreamSleep.java)
3. **种植与交易。** 成熟作物每株抽一次主产物，瓜巴、地灵、瓜巴圣天树树苗、天双芽的权重分别为 50%、30%、10%、10%；返种另算。地灵是八桩仪式的原料，天双芽可以交给 Specter 换 2 个紫水晶块，交易方向容易看反。若做交易页，应同时展示其余四笔粉红锭采购。树叶已有四条 JEI 记录，但显示的是固定基础概率；两种树苗、瓜巴种子均受时运影响，剪刀或精准采集会改为收取叶块。[作物掉落](../versions/1.20.1/src/main/resources/data/pinkkicore/loot_tables/blocks/guaba_crop.json) · [交易表](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/sunseed/Specter.java) · [树叶掉落表](../versions/1.20.1/src/main/resources/data/pinkkicore/loot_tables/blocks/)
4. **自然资源与自动发放。** 矿石、原木、叶块可共用简洁的采集说明；去皮和母树点化应写出右键工具或消耗品。伍咒之戒适合用一条有 Curios 条件的来源说明，写明自动发放即可。[矿脉与树木生成](../versions/1.20.1/src/main/resources/data/pinkkicore/worldgen/placed_feature/) · [去皮与点化](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/sunseed/SunEvents.java) · [发戒逻辑](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/compat/curios/FiveCursesRing.java)

## 药水与联动材料的统计口径

- **喷溅型牛魔药水**使用 `minecraft:splash_potion` 和 `Potion: "pinkkicore:niumo"`。明确来源有两条，牛魔台加工水瓶，以及又菜又爱玩死亡时 20% 掉落 1 瓶。两条均缺对应展示。[加工配方](../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/niumo_table/splash_potion.json) · [掉落表](../versions/1.20.1/src/main/resources/data/pinkkicore/loot_tables/entities/lao_cai.json)
- **瓜巴、雷霆瓜巴两系药水**的普通、延长和增强配方已用 Forge 可枚举的酿造配方登记，覆盖普通、喷溅、滞留三种瓶型，可由 JEI 酿造分类读取。[配方定义](../versions/1.20.1/src/main/resources/data/pinkkicore/guaba_potions.json) · [酿造注册](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/effect/GuabaPotions.java)
- **九种装备联动材料**中，魔人之魂完全缺来源；瓜巴、雷霆瓜巴、云梦、冥梦各有途径遗漏；瓜巴云梦、瓜巴冥梦、旮旯之魂、圣天之魂已有对应展示。匠魂、Tetra、寂静装备消费材料制作的部件属于材料用途。使用第三方物品 ID 的部件不计入 82 个物品。[联动材料清单](../wiki/items.md)
- **现有的六个自定义分类**为瓜巴工作台、瓜巴充电桩、雷击转换、投掷瓜巴杂鱼、圣天树仪式和树叶掉落。投鱼的七种奖励都登记为输出，因此即使没有合成配方，也可以有 JEI 来源页。[插件注册](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/client/jei/GuabaJeiPlugin.java) · [投鱼输出槽](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/client/jei/GuabaZaFishCategory.java) · [投鱼奖励池](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/item/GuabaFishDrops.java)

## 有明确获取方式，缺少 JEI 来源（19）

| 物品 | ID | 可查来源 | 缺少的来源或说明 |
| --- | --- | --- | --- |
| 爪子 | `chicken_claw` | — | 鸡死亡时 50% 掉 1 个，需开启生物掉落 |
| 串子 | `chuan_zi` | — | 牢寒死亡掉 1–3 个 |
| 深层粉红矿石 | `deepslate_pink_ore` | — | 主世界地下矿脉，以铁级以上精准采集镐取得矿石方块 |
| 魔人之魂 | `demon_soul` | — | 牛魔台加工 1 个旮旯之魂 → 1 个魔人之魂 |
| 碎玻璃 | `glass_shards` | — | 徒手或非精准采集破坏玻璃、玻璃板（Forge 标签），每块 1 个 |
| 瓜巴圣天树树叶 | `guaba_sunavalon_leaves` | — | 自然生成或种植瓜巴圣天树，用剪刀或精准采集取得叶块 |
| 瓜巴圣天树原木 | `guaba_sunavalon_log` | — | 主世界自然生成或种植瓜巴圣天树后砍取 |
| 粉红矿石 | `pink_ore` | — | 主世界地下矿脉，以铁级以上精准采集镐取得矿石方块 |
| 雨水 | `rainwater` | — | 身处露天降雨处，手持玻璃瓶对空气右键，瞄准处不能有方块或水源 |
| 伍咒之戒 | `ring_of_five_curses` | — | 安装 Curios 后，首次发放时自动装备到粉饰槽；已有角色也可获一次 |
| 沉默之核 | `silence_core` | — | 默感死亡掉 1–3 个 |
| 愁神之泪 | `sorrow_tear` | — | 浇愁猫死亡固定掉 1 个 |
| 去皮瓜巴圣天树原木 | `stripped_guaba_sunavalon_log` | — | 用斧右键对应的原木去皮，再采集 |
| 去皮圣天母树原木 | `stripped_sunavalon_mother_log` | — | 用斧右键对应的原木去皮，再采集 |
| 圣天母树树叶 | `sunavalon_mother_leaves` | — | 种植圣天母树，用剪刀或精准采集取得叶块 |
| 圣天母树原木 | `sunavalon_mother_log` | — | 种植圣天母树后砍取 |
| 圣种之地灵 | `sunseed_loci` | — | 收获成熟瓜巴作物，主产物有 30% 为 1 个地灵 |
| 圣种之天双芽 | `sunseed_twin` | — | 收获成熟瓜巴作物，主产物有 10% 为 1 个天双芽 |
| 张哥之爱 | `zhang_fav` | — | 张小弟掉 1–2 个，张哥掉 4–10 个；可用石中剑召出 |

## JEI 已有结果，仍缺获取途径（12）

杂鱼的 30/130 只在钓到原版四种鱼时判定。按 R 查杂鱼目前只见投鱼奖励，制作瓜巴杂鱼又要先有杂鱼，因此 JEI 会把第一次找鱼的玩家引回原材料本身。粗粉红锭的储存块拆分也有类似问题。[钓鱼替换](../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/item/ZaFishLootModifier.java) · [打草掉种](../versions/1.20.1/src/main/resources/data/pinkkicore/loot_modifiers/guaba_seeds.json) · [矿石掉落](../versions/1.20.1/src/main/resources/data/pinkkicore/loot_tables/blocks/pink_ore.json)

| 物品 | ID | 可查来源 | 缺少的来源或说明 |
| --- | --- | --- | --- |
| 云梦 | `cloud_dream` | 投掷瓜巴杂鱼 | 主世界床头 Y=192–196，睡满 100 tick 后正常醒来得 1 个 |
| 瓜巴 | `guaba` | 合成、投掷瓜巴杂鱼 | 粉红妹、瓜巴影融、饼蛙死亡三选一，70% 掉 1–3 个；成熟瓜巴作物 50% 出 1 个 |
| 瓜巴龙蛋 | `guaba_dragon_egg` | 合成、瓜巴工作台 | 朱罗纪瓜巴龙死亡掉 1–2 枚 |
| 瓜巴种子 | `guaba_seeds` | 树叶掉落 | 不用剪刀打草（短草）有 6.25% 掉 1 粒；作物破坏返 1 粒，成熟时另有 20% 再返 1 粒；Specter 用 1 粉红锭换 1 粒 |
| 瓜巴圣天树树苗 | `guaba_sunavalon_sapling` | 树叶掉落 | 成熟瓜巴作物 10% 出 1 棵；Specter 用 5 粉红锭换 1 棵 |
| 冥梦 | `nether_dream` | 投掷瓜巴杂鱼 | 下界瓜巴床短睡满 60 tick 自然醒来得 1 个 |
| 粉红锭 | `pink_ingot` | 合成、投掷瓜巴杂鱼、熔炼、高炉 | 粉红妹、瓜巴影融、饼蛙死亡三选一，10% 掉 1–2 个 |
| 牛魔 | `pinkki_nm` | 投掷瓜巴杂鱼 | 牛魔台用 1 瓜巴加工 1 牛魔；牛人和又菜又爱玩各掉 1 个；Specter 用 5 粉红锭换 1 个 |
| 粗粉红锭 | `raw_pink` | 合成 | 用铁级以上镐正常开采两种粉红矿石掉落，时运可增加数量；已展示的合成为粗粉红块拆分 |
| 圣天母树树苗 | `sunavalon_mother_sapling` | 合成、树叶掉落 | 用圣天之魂右键已种下的瓜巴圣天树树苗，就地点化，再采集可取回树苗 |
| 雷霆瓜巴 | `thunder_guaba` | 投掷瓜巴杂鱼、瓜巴充电桩、落地瓜巴遭雷击 | 粉红妹、瓜巴影融、饼蛙死亡三选一，20% 掉 1–2 个；Specter 用 3 粉红锭换 1 个 |
| 杂鱼 | `za_fish` | 投掷瓜巴杂鱼 | 钓鱼战利品中，鳕鱼、鲑鱼、河豚或热带鱼各以 30/130 的概率被替换 |

## 已找到对应来源展示（39）

| 物品 | ID | 可查来源 | 缺少的来源或说明 |
| --- | --- | --- | --- |
| 爱猫之人 | `cat_lover` | 合成 | — |
| 闪电苦力怕刷怪蛋 | `charged_creeper_spawn_egg` | 瓜巴充电桩 | 投入原版苦力怕刷怪蛋；默认生存缺少前置刷怪蛋来源。 |
| 云梦瓜巴龙蛋 | `cloud_guaba_dragon_egg` | 合成 | — |
| 熟杂鱼 | `cooked_za_fish` | 烟熏、熔炼、营火 | 三种热加工均使用杂鱼。 |
| 反串手镯 | `counter_bracelet` | 合成 | — |
| 最爱之人 | `favorite_person` | 合成 | — |
| 旮旯游戏机 | `galgame_arcade` | 合成 | — |
| 旮旯之心 | `galgame_heart` | 合成 | — |
| 旮旯之魂 | `galgame_soul` | 合成 | — |
| 瓜巴床 | `guaba_bed` | 合成、瓜巴工作台 | — |
| 瓜巴弓 | `guaba_bow` | 瓜巴工作台 | — |
| 瓜巴充电桩 | `guaba_charging_station` | 合成 | — |
| 瓜巴云梦 | `guaba_cloud_dream` | 合成 | — |
| 瓜巴头套 | `guaba_hood` | 合成 | — |
| 瓜巴冥梦 | `guaba_nether_dream` | 合成 | — |
| 瓜巴剑 | `guaba_sword` | 瓜巴工作台 | — |
| 瓜巴工作台 | `guaba_workbench` | 合成 | — |
| 瓜巴杂鱼 | `guaba_za_fish` | 合成、瓜巴工作台 | — |
| 瓜巴手册 | `guide_book` | 合成 | — |
| 冥梦瓜巴龙蛋 | `nether_guaba_dragon_egg` | 合成 | — |
| 牛魔刀 | `niumato` | 合成 | — |
| 牛魔头盔 | `niumo_helmet` | 合成 | — |
| 牛魔台 | `niumo_table` | 合成 | — |
| 牛魔绸鬓 | `niumo_whiskers` | 合成 | — |
| 粉红之祝 | `pink_blessing` | 合成 | — |
| 粉红块 | `pink_block` | 合成 | — |
| 粉红瓜巴龙蛋 | `pink_guaba_dragon_egg` | 合成 | — |
| 粉红粒 | `pink_nugget` | 合成 | — |
| 粗粉红块 | `raw_pink_block` | 合成 | — |
| 碎雨相 | `shattered_rain` | 合成 | — |
| 默感瓜巴龙蛋 | `silence_guaba_dragon_egg` | 合成 | — |
| 无声之刃 | `silent_blade` | 合成 | — |
| 圣天之胫 | `sunavalon_greaves` | 合成 | — |
| 圣天之桩 | `sunavalon_post` | 合成 | — |
| 圣天之魂 | `sunavalon_soul` | 八桩仪式、树叶掉落 | 母树叶掉魂与八桩仪式均已登记。 |
| 圣蔓之社 | `sunvine_shrine` | 合成 | — |
| 石中剑 | `sword_in_stone` | 合成 | — |
| 雷霆瓜巴龙蛋 | `thunder_guaba_dragon_egg` | 瓜巴充电桩 | — |
| 爪巴 | `zhaoba` | 合成 | — |

## 仅查到创造获取的刷怪蛋（12）

| 物品 | ID | 可查来源 | 缺少的来源或说明 |
| --- | --- | --- | --- |
| 张哥刷怪蛋 | `big_zhang_spawn_egg` | — | 创造栏刷怪蛋 |
| 饼蛙刷怪蛋 | `bingwa_spawn_egg` | — | 创造栏刷怪蛋 |
| 牛人刷怪蛋 | `bullman_spawn_egg` | — | 创造栏刷怪蛋 |
| 朱罗纪瓜巴龙刷怪蛋 | `guaba_dragon_spawn_egg` | — | 创造栏刷怪蛋 |
| 瓜巴影融刷怪蛋 | `guaba_yingrong_spawn_egg` | — | 创造栏刷怪蛋 |
| 浇愁猫刷怪蛋 | `jiaochou_cat_spawn_egg` | — | 创造栏刷怪蛋 |
| 又菜又爱玩刷怪蛋 | `lao_cai_spawn_egg` | — | 创造栏刷怪蛋 |
| 张小弟刷怪蛋 | `little_zhang_spawn_egg` | — | 创造栏刷怪蛋 |
| 瓜巴龙刷怪蛋 | `pet_guaba_dragon_spawn_egg` | — | 创造栏刷怪蛋 |
| 粉红妹刷怪蛋 | `pinkki_spawn_egg` | — | 创造栏刷怪蛋 |
| 默感刷怪蛋 | `silence_mo_gan_spawn_egg` | — | 创造栏刷怪蛋 |
| 牢寒刷怪蛋 | `yue_tian_han_spawn_egg` | — | 创造栏刷怪蛋 |
