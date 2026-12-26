# 2026-12-10 牛魔台 JEI 加工与物品来源

变更 ID 为 `2026-12-10-jei-item-sources`。起始提交为 `a0e09d0`，目标为 Forge 1.20.1。

## 实现与验收场景

- [JEI 插件](../../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/client/jei/GuabaJeiPlugin.java)按配方类型从当前世界的配方管理器读取全部牛魔台配方，包含其他命名空间的数据包配方。每次 JEI 注册配方时重新读取。牛魔台作为设备入口，界面中两槽间的箭头可打开分类；其下方的牛头按钮用于实际加工。
- [牛魔台分类](../../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/client/jei/NiumoTableCategory.java)将原料的全部候选作为输入，使用每次消耗的数量，实际产物栈作为输出。验收时对附魔金苹果按 R 可查到消耗 8 个金苹果；对喷溅型牛魔药水按 R 可同时查到水瓶加工和生物掉落说明。向数据包加入另一条同类型配方，重新进入世界后可通过产物 R 或原料 U 找到。
- [物品信息页](../../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/client/jei/ItemSourceInfo.java)登记 18 个模组物品和带牛魔药水数据的喷溅瓶。碎玻璃、雨水说明采集方式，云梦、冥梦说明维度、睡眠时间和床的要求；生物掉落和瓜巴作物收获说明数量与概率。瓜巴的两条来源合并在同一页。文案位于 `assets/pinkkicore/lang/{zh_cn,en_us}.json` 的 `jei.pinkkicore.source.*`。这些文字描述默认玩法，整合包替换掉落表时可用资源包覆盖文案。
- [牛魔条目](../../wiki/niumo.md#niumo-table)和[手册使用说明](../../wiki/handbook.md#内容)提供查询入口，离线手册由同一份 Wiki 正文生成。[更新记录](../../wiki/changelog.md)已同步。

## 1.20.1 验证

- 离线构建及发行 JAR 校验通过。`scripts/check-jei-linkage.py` 分别对 JEI 15.2.0.27 API 和 compat 所用 15.74.0.228 发行包检查了 18 个隔离插件类的 86 处接口引用。
- 在发行 JAR 中逐项核对 19 组中英文来源键和两条手册查询说明。项目 49 项 Python 测试及 VitePress 构建通过，构建与测试记录位于 `.local/jei-item-sources-build.log`、`.local/jei-item-sources-tests.log`。
- 在隔离的回环 Forge 无头服务端额外加载一条其他命名空间的测试配方。按同一配方类型读出内置 6 条加测试 1 条，网络编解码后校验了标签候选、水瓶与牛魔药水 NBT、8 个金苹果，以及新配方的 3 个输入与 2 个带自定义 NBT 的输出。手册探针通过，服务端正常退出。日志为 `.local/guide-tests/1796909609637426000/console.log`。
- clean、compat 的完整部署回执为 `.local/hmcl/deployments/20261210-213407-877526/receipt.json`。独立核对两份已安装 JAR、发行产物和探针受测 JAR 的 SHA256 均为 `f81503abfd8dfa0f85defdf857b369d4e46190d2b851796a9f8464745a1ef617`。两个实例资源与四个已有测试世界已热同步，回执为 `.local/hmcl/hot-sync/20261210-213432-523246/receipt.json`。
- 客户端的 R/U 导航、两槽间箭头点击及文本排版待实机验收。

## 移植待办

| 目标 | 状态 | 移植时核对 |
| --- | --- | --- |
| NeoForge 1.21.1 | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| Forge 1.19.1 | 待适配/验证 | 核对对应玩法与物品注册、JEI 信息接口及原料 NBT 展示。 |
