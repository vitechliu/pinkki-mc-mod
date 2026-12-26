# 2026-12-10 · 无声之刃物品描述

- 变更 ID 为 `2026-12-10-silent-blade-tooltip`，起始提交为 `392bb32`。
- 1.20.1 的 `item/SilentBladeItem.java` 在悬停提示中追加灰色斜体描述，使用 `assets/pinkkicore/lang/{zh_cn,en_us}.json` 的 `tooltip.pinkkicore.silent_blade.flavor`。手册与 Wiki 共用[无声之刃条目](../../wiki/silence.md#silent-blade)。
- 验收时，在简体中文物品栏中悬停无声之刃，应看到“在绝对无声的环境里才能发挥出真正的效果...”。切换英文后应显示对应译文。
- `scripts/deploy-local.py` 完成 1.20.1 构建及发行包校验。已核对发行包内物品类引用的语言键、两种语言的文案、手册内容及两个实例的安装包哈希。构建日志与安装回执在 `.local/hmcl/deployments/20261210-184014-232235/`。
- `npm run wiki:build` 通过。`scripts/hot-sync.py` 已同步，两个实例语言覆盖包均已核对，回执在 `.local/hmcl/hot-sync/20261210-184030-657931/`。客户端悬停效果待实机验收。

| 目标 | 状态 | 移植注意 |
| --- | --- | --- |
| 1.21.1 NeoForge | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| 1.19.1 Forge | 待适配/验证 | 接入该版本的物品提示并检查语言资源。 |
