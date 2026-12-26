# 2026-12-03 · 伍咒之戒

- 变更 ID 为 `2026-12-03-ring-of-five-curses`，开始时 HEAD 为 `e109772`。
- Forge 1.20.1 注册单件粉饰 `pinkkicore:ring_of_five_curses`。戒指由服务端在 Curios 首次可用时发放，使用有效的 `pinkki` 槽。已有玩家同样适用。
- [戒指接入](../../versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/compat/curios/FiveCursesRing.java)独立实现发放与仪式。参考 Enigmatic Legacy 的 `CursedRing.canUnequip` 和 `getDropRule` 选择 Curios 接口。发放标记存于 Forge 的 `PlayerPersisted`，按角色和存档保存。槽位或背包暂不可用时，每秒重试一次。
- [玩家条目](../../wiki/items.md#ring-of-five-curses)同时生成离线手册，仪式的具体触发方式仅记录在开发资料与测试中。[图标源稿](../../designs/accessories/ring_of_five_curses-source.png)与 32×32 发行图分开保存，Wiki 复用发行图。

## 验收场景

1. 新玩家、更新前已存在的玩家、后来补装 Curios 的玩家均在首次符合条件时戴上一枚。若已有戒指佩戴在后面的粉饰槽，应直接记录已发放。
2. 检查空槽优先。四格已满时将首件可卸下的旧饰品完整退回背包，保留其 NBT。背包满时保持原状，腾出空间后再补戴。
3. 生存和创造模式下从普通 Curios 饰品栏取下或换装都应失败。死亡重生后戒指继续佩戴。
4. 在普通聊天中发送完整的「呜呜呜」，仅销毁发言者实际佩戴的戒指，原消息照常广播。多字、标点、命令和仅持有戒指均不触发。仪式后死亡、保存和重新登录都不补发。
5. 不安装 Curios 时，角色可以正常进服，保留以后首次补戴的资格。

## 1.20.1 验证

- `./scripts/mod.sh 1.20.1 build accessoryProbeJar -PaccessoryProbe --offline` 与 `python3 scripts/verify-artifact.py 1.20.1` 通过。发行 JAR 的 SHA256 为 `3081d62ace3355e95e0f2ae08270cc59bcf989c01a1c860454b7a0a5cc9f43c7`。
- 同一 JAR 经 `scripts/check-accessories.py` 的三个独立无头服务端验证，全部正常停服。结果位于 `.local/accessory-tests/` 中的 `1796282224209605000/result.json`（未安装 Curios）、`1796282241580711000/result.json`（5.3.5）和 `1796282258768470000/result.json`（5.14.1）。
- 两个 Curios 版本均检查普通栏位拾取许可、实际提取、背包腾位、死亡掉落和重生复制。聊天用 Forge 处理普通消息的同一异步入口验证，返回原文且只销毁发言者的戒指；另用服务器命令入口检查 `/say`。未连接图形客户端。
- 八项离线手册测试和 `npm run wiki:build` 通过。检查了 JAR 中的注册资源、发行图与 Wiki 部署目录图标一致、生成的手册条目与玩家页面不含仪式口令。已检查 32×32 图标与静态 16×16 缩图；游戏物品栏与真实多人客户端的显示待手动验收。
- 完整部署回执 `.local/hmcl/deployments/20261203-151806-295091/receipt.json` 为 installed。独立校验 clean、compat 实际安装文件与三个探针使用的 JAR 哈希一致。两个实例的资源包及各自已有测试世界的数据包均已同步，回执 `.local/hmcl/hot-sync/20261203-151839-932972/receipt.json` 为 ok。

## 移植

| 目标 | 状态 | 注意事项 |
| --- | --- | --- |
| 1.21.1 NeoForge | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| 1.19.1 Forge | 待适配/验证 | 核对 Curios 挂接方式、有效槽位、普通聊天事件与离线手册。 |
