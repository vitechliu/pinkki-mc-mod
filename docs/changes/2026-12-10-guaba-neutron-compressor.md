# 2026-12-10 · 瓜巴中子态素压缩机

变更 ID 为 `2026-12-10-guaba-neutron-compressor`。起始提交为 `564f371`，目标为 Forge 1.20.1。

## 游戏行为与源码

- 普通工作台四角黑曜石、四边中心红石粉、正中瓜巴，合成一台瓜巴中子态素压缩机。原生有序配方、配方书解锁及方块掉落位于本版本 `data/pinkkicore/`。
- `forge/compressor/` 实现四向方块、方块实体、菜单和压缩配方类型。服务端按同物品及相同标签累计，满 1000 个瓜巴产出 1 个已有的瓜巴之魂，或满 1000 个粉红锭产出 1 个粉红奇点。配方位于 `recipes/guaba_compression/`。方块实体分别保存少量原料样本、整数计数和两个物品槽。输出受阻保留本批，退料或拆机时将累计原料拆为正常大小的堆叠。
- `forge/client/CompressorScreen.java` 显示材料、计数和退料按钮。顶部接收投料，底部可取成品。`forge/client/jei/CompressionCategory.java` 读取当前压缩配方。Re:Avaritia 仅用于造型和操作参考，机器在仅装 PinkkiCore 与 GeckoLib 的环境中工作。
- 模型及奇点贴图源文件在 `designs/guaba-neutron-compressor/`。游戏手册和 Wiki 共用 `wiki/work-blocks.md`、`wiki/recipes.md` 与三张实际游戏配方，玩家更新说明在 `wiki/changelog.md`。

## 1.20.1 验证

- `./scripts/mod.sh 1.20.1 build workbenchProbeJar -PworkbenchProbe --offline` 构建通过，`python3 scripts/verify-artifact.py 1.20.1` 通过。发行 JAR 与设计稿的两件模型及贴图逐一相同，包含全部三条手册配方引用。
- `scripts/tests/workbench_probe/CompressorChecks.java` 在独立 Forge 47.4.28、GeckoLib 4.4.9 服务端验证正确与错误角料、顶部投料、底部输出、Shift 投料、拒绝混料。960 + 64 个瓜巴实际生成 1 个魂并剩余 24 个；退料返还 24 个。粉红锭满 1000 遇异种成品、同种满槽均等待，存档数据恢复后取出成品仅结算一次。拆机掉回 127 个原料。服务端正常退出，记录在 `.local/workbench-tests/1796917327414678000/result.json`。
- `designs/guaba-neutron-compressor/validate.py` 验证 38 个部件、UV、模型、纹理和离线预览一致。`check-jei-linkage.py` 对 JEI 15.2.0.27 API 和 15.20.0.129 发行包均通过。49 项 Python 测试与 VitePress 本地构建通过。
- 完整部署回执为 `.local/hmcl/deployments/20261210-234238-272758/receipt.json`。clean 与 compat 的安装 JAR、发行包及无头受测包 SHA256 均为 `179c2456298ebb4b405ed75f5db50ed875401bd1083f9b0ebdf6f2f407328897`。两个资源包与四个测试世界的数据包已热同步，记录为 `.local/hmcl/hot-sync/20261210-234316-964541/receipt.json`。
- 游戏图形客户端未启动。可在测试实例中放置机器，检查正面朝向、打开界面时的材料计数及按钮，并在 JEI 对粉红奇点按 R 查看加工来源。

## 移植待办

| 目标 | 状态 | 差异 |
| --- | --- | --- |
| NeoForge 1.21.1 | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| Forge 1.19.1 | 待适配/验证 | 配方与菜单 API、客户端绘制、JEI，以及本版本瓜巴之魂的注册情况。 |
