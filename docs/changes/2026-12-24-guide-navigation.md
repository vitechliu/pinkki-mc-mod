# 2026-12-24 百科与瓜巴手册目录、召唤说明

变更 ID 为 `2026-12-24-guide-navigation`，起点为 `50af58a`。仅调整玩家内容、手册编排和校验，沿用版本 1 的手册 JSON。召唤、掉落和饰品逻辑未改动。

## 目录与内容

- `wiki/.vitepress/config.mts` 和 `scripts/generate-guide.py` 分别维护网页与离线目录。原先用首个物品代替分类落点，且部分标题合并了两个独立条目。现在粉饰与刷怪蛋有同名总览，最爱之人、旮旯之心、牛魔头盔、牛魔绸鬓等保留独立入口。首页和序章的分类入口指向分类页。
- [瓜巴龙与变种](../../wiki/bosses.md#guaba-dragons)收录野生龙和六种宠物。离线手册把 [默感瓜巴龙](../../wiki/silence.md#silence-dragon)及其配方排在宠物表后，保留原先的三个详情锚点。网页从系列总览和变种表跳到原配方。
- 生物与道具原本分属不同章节，直接从生物条目开始阅读会跳过道具说明。对照 1.20.1 的 GuabaSourceItem、LittleWhiteRat、SwordInStoneBlock、GuabaDragonEggItem、刷怪蛋注册和群系数据，补充召唤、转化、自然生成条件及配方回链。同步 `wiki/changelog.md`。
- `scripts/tests/test_guide.py` 对照四组侧栏、实际标题和生成目录，按 Curios 粉饰标签核对链接，检查龙族归类和生物条目内的召唤信息。`scripts/tests/guide_probe/GuideProbe.java` 补齐既有的第八章世界结构断言。

## 验收与验证

1. 分别在百科和手册从武器与饰品进入粉饰，应能找到全部 12 件可佩戴物品。点击最爱之人，应到达它自己的配方。
2. 生物侧栏仅有一个瓜巴龙系列入口。点击默感变种可查看其龙蛋合成图，原有道具页链接仍能直达。
3. 从小白、白圣帝君、张小弟与张哥条目查看前置操作，点击瓜巴之源或石中剑可到对应配方。槌子蛇可回查忘我界入口。
4. 1.20.1 手册定向测试 11 项通过，见 `.local/guide-nav-tests.log`。npm ci、npm run wiki:build 通过，见 `.local/guide-nav-wiki.log`。本地生成的 24 个页面共 278 个不同站内目标，路径和锚点检查通过。
5. `./scripts/mod.sh 1.20.1 build guideProbeJar -PguideProbe` 和 `python3 scripts/verify-artifact.py 1.20.1` 通过。运行 `scripts/check-guide.py` 加载 GeckoLib 4.4.9，独立服务端就绪、探针通过、正常退出，见 `.local/guide-tests/1798081425655468000/result.json`。
6. `scripts/deploy-local.py` 回执 `.local/hmcl/deployments/20261224-110420-331040/receipt.json` 为 installed。clean、compat 实际安装文件、发行包与探针受测包 SHA256 均为 `0e11be67582691d24bd3fca2c597ba11f1989c4445bda69eee10018a94d4c7f6`。两个实例和四个测试世界的热同步回执 `.local/hmcl/hot-sync/20261224-110438-440338/receipt.json` 为 ok。
7. 未启动客户端，手册排版、点击和返回位置仍需实机验收。未发布线上 Wiki。

| 目标 | 状态 | 后续核对 |
| --- | --- | --- |
| 1.21.1 NeoForge | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| 1.19.1 Forge | 待适配/验证 | 按需核对旧版手册的版本过滤、合并章节和锚点。 |
