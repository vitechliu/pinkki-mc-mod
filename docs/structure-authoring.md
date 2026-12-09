# 从原版存档制作 PinkkiCore 结构

适用于 Minecraft Java 1.20.1 / Forge。第一次可以只截一间有屋顶、门和单箱的小屋，先确认边界、方向和箱子，再决定它在哪里自然生成。下文以 `pinkkicore:wayside_house` 为例，文件名和生成频率均为示例。

## 在存档副本里截出建筑

1. 退出世界后复制存档，在副本里开启创造模式和命令权限。优先选用 1.20.1 世界。若源存档较新，在对应版本的副本中导出，另行检查目标版本的方块、方块状态、物品和方块实体格式。直接调低 NBT 的 `DataVersion` 无法完成降级。
2. 输入 `/give @s minecraft:structure_block`，把结构方块放在选区外，切到「保存 / Save」，名称填 `pinkkicore:wayside_house`。记录选区最小和最大 XYZ 坐标。**相对位置 = 最小坐标 − 结构方块坐标，大小 = 最大坐标 − 最小坐标 + 1**，三轴分别计算。例如结构方块在 `99 63 199`，要保存 `100 64 200` 到 `110 70 208`，相对位置填 `1 1 1`，大小填 `11 7 9`。
3. 查看边框，沿四周检查屋檐、地下室、烟囱与地基。截到的空气会随普通模板放置并清空目标方块。房间内部需要留空的地方保留空气；需要保留目的地地形的边角，可以在制作副本里填 `minecraft:structure_void`。有意包含的地基保留，外部多余土层从选区裁掉。
4. Java 1.20.1 结构方块每轴最多 48 格。超出的建筑按墙缝或楼层拆分，例如 `wayside_house/west` 和 `wayside_house/east`，记录各片最小坐标相对于整体原点的偏移。检查接缝处的门、床、红石和双格方块。装饰画、物品展示框和盔甲架属于实体，需要打开「包含实体」。如开启，先移走附近无关实体。
5. 先按下一节设置宝箱，再在界面点击「保存」。磁盘文件在 `<世界>/generated/pinkkicore/structures/wayside_house.nbt`，名称中的子目录也会保留。将这个文件交给本地预览页检查，然后回到制作副本修正并重新保存。[结构方块用法](https://minecraft.wiki/w/Structure_Block) · [本地预览使用说明](../tools/structure-preview/README.md)

## 给指定箱子配置奖励

同一建筑里的箱子可以分别引用不同的表，也可以共用一张表。例如入口补给箱引用 `pinkkicore:chests/wayside_house`，地下室珍宝箱引用另一张表。**箱子的方块实体 NBT 决定用哪张表，表里的池决定给什么、给几次。**

在没有 Lootr 的制作副本里先准备一个空的原版单箱，再为它绑定表。命令中的 `100 65 203` 换成箱子的世界坐标。第一条保留已有空箱的朝向，第二条读取表名供核对。原版制作世界可以先记录这个资源 ID，真正抽取时才需要装有 PinkkiCore 物品和对应表的测试环境。

```mcfunction
/data merge block 100 65 203 {LootTable:"pinkkicore:chests/wayside_house"}
/data get block 100 65 203 LootTable
```

也可在空位直接创建带表的箱子，朝向按场景改。绑定后保持箱子未开，避免漏斗抽取，直接保存结构。原版首次展开战利品后会把表引用变成实际库存，导出这样的箱子将固化物品。普通装饰箱若只需共享固定陈设，则可以保留实际库存。

```mcfunction
/setblock 100 65 203 minecraft:chest[facing=north]{LootTable:"pinkkicore:chests/wayside_house"}
```

在项目创建 `versions/1.20.1/src/main/resources/data/pinkkicore/loot_tables/chests/wayside_house.json`。这是开箱奖励，破坏箱子的方块掉落由另一套表控制。此例的第一个池每次提供 1 个项目已注册的「瓜巴」。第二个池额外抽一次，面包和火把权重为 3 和 1，对应 75% 和 25%。若只需要必出物品，保留第一个池即可。默认不设置固定的 `LootTableSeed`。

```json
{
  "type": "minecraft:chest",
  "pools": [
    {
      "rolls": 1,
      "entries": [
        { "type": "minecraft:item", "name": "pinkkicore:guaba" }
      ]
    },
    {
      "rolls": 1,
      "entries": [
        { "type": "minecraft:item", "name": "minecraft:bread", "weight": 3 },
        { "type": "minecraft:item", "name": "minecraft:torch", "weight": 1 }
      ]
    }
  ]
}
```

### 安装 Lootr 后发生什么

| 游玩环境 | 玩家打开箱子时的结果 |
| --- | --- |
| PinkkiCore，无 Lootr | 原版按表生成一份共享库存。第一人拿走瓜巴，后来者看到拿取后的箱子。 |
| PinkkiCore + Lootr，默认允许转换 | 服务端把符合条件的单箱换为 `lootr:lootr_chest`，保留表和种子。每个玩家首次打开时生成自己的库存，本例每人都有 1 个瓜巴。默认配置下同一玩家再次打开会看到自己留下的物品。 |

此方案不需要给 PinkkiCore 新增 Lootr API 依赖，也不需要为每个结构添加白名单。Lootr 的 Forge `1.20` 分支在容器加入区块时登记候选，服务端 tick 等待附近区块就绪，再检查维度、战利品表和可替换的容器类型；只装了实际物品、缺少 `LootTable` 的普通箱子会被跳过。替换时将箱子类型设为单箱，制作时用独立单箱即可准确控制每个奖励点。玩家库存以 UUID 保存。[登记候选](https://github.com/LootrMinecraft/Lootr/blob/e791aa92234dcd2a884376f8a1bf9ea5a0f455d0/src/main/java/noobanidus/mods/lootr/mixins/MixinLevelChunk.java) · [转换与继承表名](https://github.com/LootrMinecraft/Lootr/blob/e791aa92234dcd2a884376f8a1bf9ea5a0f455d0/src/main/java/noobanidus/mods/lootr/block/entities/TileTicker.java) · [按玩家保存库存](https://github.com/LootrMinecraft/Lootr/blob/e791aa92234dcd2a884376f8a1bf9ea5a0f455d0/src/main/java/noobanidus/mods/lootr/data/ChestData.java)

若有 Lootr 仍出现普通箱子，先在未开箱的测试副本查 `LootTable`，等周围区块加载，再核对服务端 `config/lootr-common.toml` 的 `disable`、维度黑白名单、`loot_table_blacklist` 和 `loot_modid_blacklist`。若箱子已转换但没有预期物品，用下文的 `/loot` 命令单测表名与数据包，再查服务端日志。默认 `randomise_seed = true` 会为玩家随机取种，必出物品仍由表控制。这里核对的是 Forge 源码快照 `e791aa92234d`，多人行为需要在实际整合包验收。[配置与容器映射](https://github.com/LootrMinecraft/Lootr/blob/e791aa92234dcd2a884376f8a1bf9ea5a0f455d0/src/main/java/noobanidus/mods/lootr/config/ConfigManager.java) · [取种逻辑](https://github.com/LootrMinecraft/Lootr/blob/e791aa92234dcd2a884376f8a1bf9ea5a0f455d0/src/main/java/noobanidus/mods/lootr/impl/LootrAPIImpl.java)

## 放入模组并测试模板

预览确认后，将手选的 `.nbt` 复制到 `versions/1.20.1/src/main/resources/data/pinkkicore/structures/wayside_house.nbt`，战利品表放在上节对应的 `loot_tables` 目录。1.20.1 这两个目录都是复数。游戏会从资源加载模板和表，单纯放置模板无需写 Java。

在装有对应资源的独立测试世界中，可以分别执行：

```mcfunction
/loot give @s loot pinkkicore:chests/wayside_house
/place template pinkkicore:wayside_house ~ ~ ~
```

第一条只验证抽取结果。第二条会在当前位置实际放置建筑，应选空地，检查地基、门的方向、实体及箱子。使用和制作世界不同的测试世界，可以避免同名 `generated/` 文件遮住 JAR 中的模板。用无 Lootr 环境检查共享库存，再用有 Lootr 环境的两名玩家依次取同一只新箱子，分别核对独立库存和重复打开行为。

## 需要自然生成时增加三个 JSON

所有以下路径相对 `versions/1.20.1/src/main/resources/data/pinkkicore/`。这里以平原上的单栋房屋为例，只有一个起始模板，无需往房屋里放拼图方块。

**1. 模板池** `worldgen/template_pool/wayside_house/start.json` 选择建筑模板。

```json
{
  "fallback": "minecraft:empty",
  "elements": [
    {
      "weight": 1,
      "element": {
        "element_type": "minecraft:single_pool_element",
        "location": "pinkkicore:wayside_house",
        "processors": "minecraft:empty",
        "projection": "rigid"
      }
    }
  ]
}
```

**2. 结构定义** `worldgen/structure/wayside_house.json` 选择群系、起始高度和地形适配。此处只允许普通平原，起点按世界生成时的地表高度放置；山坡上的地基和入口高度要抽查。需要多种群系时可用自定义群系标签来维护范围。

```json
{
  "type": "minecraft:jigsaw",
  "biomes": ["minecraft:plains"],
  "step": "surface_structures",
  "spawn_overrides": {},
  "terrain_adaptation": "none",
  "start_pool": "pinkkicore:wayside_house/start",
  "size": 1,
  "start_height": { "absolute": 0 },
  "project_start_to_heightmap": "WORLD_SURFACE_WG",
  "max_distance_from_center": 80,
  "use_expansion_hack": false
}
```

**3. 结构集** `worldgen/structure_set/wayside_house.json` 控制候选位置的分布。`spacing` 和 `separation` 以区块为单位，前者必须大于后者；`salt` 为本结构集选用独立正整数。一个分区有候选点，还要满足群系等条件才实际生成。

```json
{
  "structures": [
    { "structure": "pinkkicore:wayside_house", "weight": 1 }
  ],
  "placement": {
    "type": "minecraft:random_spread",
    "spacing": 32,
    "separation": 8,
    "salt": 18492037
  }
}
```

若建筑已切成多片，一座固定建筑需要记录每片偏移并组装。可以给相邻片放置拼图方块，用父片的目标池和目标名称匹配子片的池与名称，连接面相向，并按层数增加 `size`。把两片简单放进同一个池，只会抽选候选模板。用 `/place structure` 验证组装后，再调密度。[原版 1.20.1 结构定义对照](https://github.com/misode/mcmeta/blob/1.20.1-data/data/minecraft/worldgen/structure/trail_ruins.json) · [拼图方块字段](https://minecraft.wiki/w/Jigsaw_Block)

世界生成注册表在世界打开时读取。重开独立测试世界或重启测试服务端，再按下列顺序验收，选择尚未生成的区块检查自然分布。已有区块通常会保留原状。

```mcfunction
/place structure pinkkicore:wayside_house ~ ~ ~
/locate structure pinkkicore:wayside_house
```

`/place structure` 检查已注册结构及其模板池能否构造建筑；`/locate structure` 检查结构集能否定位候选，最后到返回坐标检查实际生成、入口与地面衔接。只测试 `/place template` 无法覆盖这两项。

## 正式收入 PinkkiCore

提交选定模板、战利品表及需要的世界生成 JSON，补充玩家手册、Wiki 条目、玩家更新记录和 `docs/changes/` 开发记录。构建、验包、资源同步和本地 clean / compat 安装按项目流程执行。正式 JAR 验收时移除测试覆盖包，核对发行包内确有相应 `data/pinkkicore/` 条目，在独立测试世界复查。本文示例仅用于制作说明。[开发流程](development-workflow.md) · [热同步与移除覆盖包](hot-sync.md)
