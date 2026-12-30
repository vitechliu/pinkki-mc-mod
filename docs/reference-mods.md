# Mod 源码参考库

本地源码统一放在 `.local/mod-sources/`，优先选取 Minecraft **1.20.1** 对应分支。该目录已由根 `.gitignore` 的 `.local/` 规则忽略，源码不纳入 PinkkiCore Git，也不参与项目构建。

## 当前索引

首批于 2026-10-23 下载并检查；Curios API 于 2026-10-28 补充；神秘遗物于 2026-11-27 补充；幸运方块于 2026-12-04 补充；Lootr 于 2026-12-07 补充。Re:Avaritia 于 2026-12-10 补充。以下均为独立 Git 浅克隆（`--depth 1 --single-branch`），包含所选提交的完整工作树，未下载完整历史或其他分支。保留上游许可证或版权声明原文。

| Mod | 本地子目录 | 上游仓库 | 分支 | 下载时提交 |
| --- | --- | --- | --- | --- |
| 通用机械 | `Mekanism/` | [mekanism/Mekanism](https://github.com/mekanism/Mekanism) | `1.20.x` | [96c736241e30](https://github.com/mekanism/Mekanism/commit/96c736241e308a9cf1c73f7dcfa9aa221ea559d3) |
| EnderIO | `EnderIO/` | [Team-EnderIO/EnderIO](https://github.com/Team-EnderIO/EnderIO) | `1.20.1` | [18ee1b17bf68](https://github.com/Team-EnderIO/EnderIO/commit/18ee1b17bf6879298e911fff751204b07f2e4228) |
| 神秘学 | `Occultism/` | [klikli-dev/occultism](https://github.com/klikli-dev/occultism) | `version/1.20.1` | [a02238484fed](https://github.com/klikli-dev/occultism/commit/a02238484fed53ad58452858e8d70e2b33c2eff7) |
| 铁魔法 | `IronsSpellbooks/` | [iron431/irons-spells-n-spellbooks](https://github.com/iron431/irons-spells-n-spellbooks) | `1.20.1-legacy` | [b928995887aa](https://github.com/iron431/irons-spells-n-spellbooks/commit/b928995887aa362467fa999a9c9fb86419f00f2d) |
| 永恒枪械工坊·零 | `TACZ/` | [MCModderAnchor/TACZ](https://github.com/MCModderAnchor/TACZ) | `1.20.1` | [b482eff8c94a](https://github.com/MCModderAnchor/TACZ/commit/b482eff8c94a733ac8d0910193fca3893954027c) |
| 车万女仆 | `TouhouLittleMaid/` | [TartaricAcid/TouhouLittleMaid](https://github.com/TartaricAcid/TouhouLittleMaid) | `1.20` | [8a3ac5e9eacf](https://github.com/TartaricAcid/TouhouLittleMaid/commit/8a3ac5e9eacf0c6d63adf8832949f3ce81484fe6) |
| 神化 | `Apotheosis/` | [Shadows-of-Fire/Apotheosis](https://github.com/Shadows-of-Fire/Apotheosis) | `1.20` | [785d26e1f755](https://github.com/Shadows-of-Fire/Apotheosis/commit/785d26e1f755bdcd97351b33f203cb9d9a33948a) |
| 应用能源2 | `Applied-Energistics-2/` | [AppliedEnergistics/Applied-Energistics-2](https://github.com/AppliedEnergistics/Applied-Energistics-2) | `forge/1.20.1` | [1c2f96e70ca6](https://github.com/AppliedEnergistics/Applied-Energistics-2/commit/1c2f96e70ca6b61e8120482923e9775d772fd9e7) |
| 精妙背包 | `SophisticatedBackpacks/` | [P3pp3rF1y/SophisticatedBackpacks](https://github.com/P3pp3rF1y/SophisticatedBackpacks) | `1.20.x` | [3f7e10d15d5e](https://github.com/P3pp3rF1y/SophisticatedBackpacks/commit/3f7e10d15d5e3f8b8a975f52b780cd2dd79d621f) |
| 匠魂3 | `TinkersConstruct/` | [SlimeKnights/TinkersConstruct](https://github.com/SlimeKnights/TinkersConstruct) | `1.20.1` | [f4e77d43f39b](https://github.com/SlimeKnights/TinkersConstruct/commit/f4e77d43f39ba1047bf93ae816b7e1beaab514c2) |
| JEI（Just Enough Items） | `JustEnoughItems/` | [mezz/JustEnoughItems](https://github.com/mezz/JustEnoughItems) | `1.20.1` | [f1b7b7bd0d8a](https://github.com/mezz/JustEnoughItems/commit/f1b7b7bd0d8a0f55d90d1426cb84cb1a267d2a36) |
| JER（Just Enough Resources） | `JustEnoughResources/` | [way2muchnoise/JustEnoughResources](https://github.com/way2muchnoise/JustEnoughResources) | `1.20.1` | [62cbeaf4375e](https://github.com/way2muchnoise/JustEnoughResources/commit/62cbeaf4375e11701e2533f9f4fffc4040570351) |
| Curios API（饰品栏） | `Curios/` | [TheIllusiveC4/Curios](https://github.com/TheIllusiveC4/Curios) | `1.20.x` | [a91da6ba2396](https://github.com/TheIllusiveC4/Curios/commit/a91da6ba2396f6ed9042c8a47a471ca5efc97da8) |
| 神秘遗物（Enigmatic Legacy） | `Enigmatic-Legacy/` | [Aizistral-Studios/Enigmatic-Legacy](https://github.com/Aizistral-Studios/Enigmatic-Legacy) | `1.20.X` | [a0294f119a0a](https://github.com/Aizistral-Studios/Enigmatic-Legacy/commit/a0294f119a0a84a4627b008bc90fe31808dbf596) |
| 幸运方块（Lucky Block） | `LuckyBlock/` | [alexsocha/luckyblock](https://github.com/alexsocha/luckyblock) | `forge-1.20.1` | [c975ac2b0f00](https://github.com/alexsocha/luckyblock/commit/c975ac2b0f00b19a4d84fce58c846409cf96c998) |
| Lootr | `Lootr/` | [LootrMinecraft/Lootr](https://github.com/LootrMinecraft/Lootr) | `1.20` | [e791aa92234d](https://github.com/LootrMinecraft/Lootr/commit/e791aa92234dcd2a884376f8a1bf9ea5a0f455d0) |
| 无尽贪婪：重生（Re:Avaritia） | `Re-Avaritia/` | [Nova-Committee/Re-Avaritia](https://github.com/Nova-Committee/Re-Avaritia) | `forge/1.20.1` | [c8c086caff2b](https://github.com/Nova-Committee/Re-Avaritia/commit/c8c086caff2b9018ac0f8257d2dc80675861468b) |
| FTB Quests | `FTB-Quests/` | [FTBTeam/FTB-Quests](https://github.com/FTBTeam/FTB-Quests) | `1.20.1/main` | [a74ee04bf80e](https://github.com/FTBTeam/FTB-Quests/commit/a74ee04bf80e7fba2c8475112a07ace4a4abd0a6) |
| FTB Library | `FTB-Library/` | [FTBTeam/FTB-Library](https://github.com/FTBTeam/FTB-Library) | `1.20.1/main` | [a5e77c17763c](https://github.com/FTBTeam/FTB-Library/commit/a5e77c17763c56b1fda75a11e24849f9fee92fb1) |
| FTB Teams | `FTB-Teams/` | [FTBTeam/FTB-Teams](https://github.com/FTBTeam/FTB-Teams) | `1.20.1/main` | [f7dcaa9c6645](https://github.com/FTBTeam/FTB-Teams/commit/f7dcaa9c6645ff6d0e0613c48b0836572224c8a6) |
| Architectury API | `Architectury-API/` | [architectury/architectury-api](https://github.com/architectury/architectury-api) | `1.20` | [22caa2810877](https://github.com/architectury/architectury-api/commit/22caa2810877d03f0653cbcd0e1ea0114fcf6dd0) |

以上源码均已核对 1.20.1 目标或上游兼容声明；Lootr 使用 1.20 编译基线并声明兼容 1.20.1，详见下文。铁魔法使用 `1.20.1-legacy`，其配置版本为 `1.20.1-3.4.0.11`；另一个 `1.20.1-dragon` 分支配置版本为 `1.20.1-3.1.7.1`。应用能源 2 选用 Forge 分支。这里的源码快照不代表对应发行包已经构建或运行验证。

机器可读清单位于 `.local/mod-sources/sources.json`，记录 URL、分支、完整提交号、版本配置位置和许可证文件；每个仓库的下载日志位于同目录的 `<目录名>.clone.log`。

## 查找实现

多数仓库的主要 Java 入口在 `<子目录>/src/main/java/`，资源在 `<子目录>/src/main/resources/`；部分项目另有 API、数据生成及其他 source set，可按仓库结构继续查找。

JEI 为多模块项目，优先查看 `JustEnoughItems/Forge/`、`ForgeApi/`、`Common/`、`CommonApi/`、`Gui/` 和 `Library/` 下的 `src/main/java/`，分别参考 Forge 适配、公共 API、界面和配方展示实现。

JER 同样采用多模块结构，Forge 适配与 API 位于 `JustEnoughResources/Forge/`、`ForgeApi/`，共享实现与 API 位于 `Common/`、`CommonApi/`，可从这些模块的 `src/main/java/` 查找资源分布与掉落展示实现。

Curios API 对应饰品栏扩展，当前参考版本为 `5.14.1+1.20.1`（Forge）。后续饰品开发可优先查看 `Curios/src/main/java/top/theillusivec4/curios/api/` 下的 `CuriosApi`、`type/capability/ICurioItem`、`ICurio`，以及 `client/ICurioRenderer`、`CuriosRendererRegistry`。本次仅下载参考源码，未将 Curios 加入 PinkkiCore 依赖。官方槽位清单与专属粉饰设计见 [Curios 接入约定](curios-integration.md)。

神秘遗物采用官方 `1.20.X` 分支，构建配置为 Minecraft `1.20.1` / Forge，Mod 版本 `2.30.1`。主源码位于 `Enigmatic-Legacy/src/main/java/com/aizistral/enigmaticlegacy/`，可参考饰品及 Curios 接入实现；授权文件为上游自定义的 `Enigmatic Legacy License, II Edition`（`LICENSE.md`），复用代码与资源前需单独核对。

幸运方块采用原作者 Alex Socha（PlayerInDistress）的 `alexsocha/luckyblock` 仓库，选取 `forge-1.20.1` 分支。`project.yaml` 的 Forge 项目配置为 Minecraft `1.20.1`、Mod `13.0`；同一快照还包含其他平台目录，不代表那些平台也使用 1.20.1。随机结果核心位于 `LuckyBlock/common/src/commonMain/kotlin/drop/DropEvaluator.kt`，共享 JVM 适配在 `common/src/jvmMain/`，Forge 适配在 `forge/src/main/`。该快照根目录没有独立 LICENSE 文件，版权声明位于 `README.md`，为 All Rights Reserved；源码公开不代表可直接复制代码或资源到 PinkkiCore。

Lootr 采用官方 `LootrMinecraft/Lootr` 的 `1.20` Forge 维护分支，版本 `0.7.35.94`；同仓库 `1.20.1` 分支配置版本为较旧的 `0.7.30.75`。所选分支 `gradle.properties` 使用 Minecraft `1.20` / Forge `46.0.14` 编译基线，并通过 `curse_versions=1.20, 1.20.1` 声明发行兼容范围；本次未构建或运行验证。主源码位于 `Lootr/src/main/java/noobanidus/mods/lootr/`，可从 `block/entities/` 查找容器实现；许可证为根目录 `LICENSE`（MIT）。

Re:Avaritia 随 `forge/1.20.1` 分支下载的快照配置为 Mod `1.4.4-release`。主源码位于 `Re-Avaritia/src/main/java/committee/nova/mods/avaritia/`，可从 `client/screen/craft/ExtremeCraftScreen.java` 和 `core/singularity/SingularityReloadListener.java` 查找极限合成界面和奇点数据加载。上游 MIT 许可证见根目录 `LICENSE`。

FTB Quests 的 Forge 元数据列出三个必需前置：FTB Library、FTB Teams 和 Architectury API。FTB Teams 依赖 FTB Library 和 Architectury API，FTB Library 也依赖 Architectury API。所选 FTB 分支面向 Minecraft 1.20.1，版本分别为 Quests 2001.4.22、Library 2001.2.13、Teams 2001.3.2。Architectury API 采用 9.2 系列的 `1.20` 分支，编译基线为 1.20，上游配置覆盖 1.20.1。FTB XMod Compat 和 Item Filters 用于可选联动。四个仓库的共享源码在 `common/src/main/java/`，Forge 适配在 `forge/src/main/java/`。FTB 三个分支的 Forge 元数据均标注 All Rights Reserved，Architectury API 的许可证见根目录 `LICENSE.md`。

从 PinkkiCore 根目录搜索；由于 `.local/` 被忽略，`rg` 需要显式加 `--no-ignore`：

```bash
# 跨仓库搜索 Java 实现
rg --no-ignore -n -g '*.java' -g '*.kt' 'class .*Screen|MenuType|Capability' .local/mod-sources

# 查找模型、语言、配方等资源
rg --files --no-ignore .local/mod-sources/TinkersConstruct/src/main/resources

# 查看当前分支和提交
git -C .local/mod-sources/Mekanism log -1 --oneline
```

## 补充下载与更新

新电脑可按表中仓库和分支逐一恢复，例如：

```bash
mkdir -p .local/mod-sources
git clone --depth 1 --single-branch --branch 1.20.x \
  https://github.com/mekanism/Mekanism.git .local/mod-sources/Mekanism
```

需要更新时先检查本地改动，再显式拉取所选分支。例如：

```bash
git -C .local/mod-sources/Mekanism status --short
git -C .local/mod-sources/Mekanism pull --ff-only
```

有本地改动时先保留改动；不使用强制重置覆盖。更新后同步本索引及本地 `sources.json` 的提交与版本证据。需要历史时再按需 `git fetch --deepen` 或 `--unshallow`。

参考实现及资源时遵守各上游许可证，具体复用前检查对应文件的授权；PinkkiCore 的 MIT 许可证不替代上游授权。

本次仅建立开发参考资料，不改变游戏行为，因此无需同步游戏内手册、玩家 Wiki 或创建功能适配待办。
