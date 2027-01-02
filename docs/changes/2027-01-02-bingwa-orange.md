# 2027-01-02：饼蛙的橘子

- 变更 ID：2027-01-02-bingwa-orange，起始 HEAD 为 `80471d1`。
- 1.20.1 Forge 新增 `pinkkicore:bingwa_orange`，使用原版 `Foods.APPLE`。饼蛙增加独立的单次掉落池，保留原有三选一材料。
- 代码在 `versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/` 下的 `item/ModItems.java` 和 `client/jei/ItemSourceInfo.java`。同版本资源在 `assets/pinkkicore/{lang,models/item,textures/item}` 和 `data/pinkkicore/loot_tables/entities/bingwa.json`。
- 玩家说明见 `wiki/tools.md`、`wiki/bosses.md`、`wiki/changelog.md`，由 `scripts/generate-guide.py` 将道具与生物条目编入手册。
- 验收：普通死亡与非玩家击杀均应额外掉落 1 个橘子，抢夺不加量，关闭 doMobLoot 时无掉落。饥饿时吃下一个，效果同苹果。客户端待检查物品栏图标、进食、JEI 来源与手册跳转。
- 1.20.1 验证：`./scripts/mod.sh 1.20.1 build wildlifeProbeJar -PwildlifeProbe`、`python3 scripts/verify-artifact.py 1.20.1` 通过。用 `scripts/check-wildlife.py` 加载发行包和 GeckoLib 4.4.9，苹果属性、1000 组种子、非玩家击杀、掉落开关均通过，正常停服，见 `.local/wildlife-tests/1798877702598546000/result.json`。未单独模拟抢夺。Wiki 使用 `npm ci --offline`、`npm run wiki:build` 通过，见 `.local/orange-wiki.log`。
- 移植时核对食物属性、创造栏注册、实体掉落表目录和 JEI 接口，同步资源并调整手册版本条件。

| 目标 | 状态 | 说明 / 验证证据 |
| --- | --- | --- |
| 1.21.1 NeoForge | 待适配/验证 | 按需移植 |
| 1.19.1 Forge | 待适配/验证 | 按需移植 |
