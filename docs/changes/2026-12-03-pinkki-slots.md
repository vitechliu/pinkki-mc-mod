# 2026-12-03 · 粉饰槽扩容

- 变更 ID 为 `2026-12-03-pinkki-slots`，开始时 HEAD 为 `b5b6b0c`。
- 1.20.1 安装 Curios 后，玩家的默认粉饰槽从 2 格增加到 4 格。[槽位定义](../../versions/1.20.1/src/main/resources/data/pinkkicore/curios/slots/pinkki.json)继续使用 `pinkki` 和 `SET`。
- [接入约定](../curios-integration.md)、[玩家 Wiki 与离线手册共用条目](../../wiki/galgame.md#favorite-person)及[玩家更新记录](../../wiki/changelog.md)同步说明了开局数量。

## 验收场景

在默认数据下创建玩家，检查粉饰槽为 4 格。将旮旯之心放在第 3 格、最爱之人放在第 4 格，确认已有旮旯提高一级，且张哥无法攻击玩家。将第 4 格换成第二颗旮旯之心，等级应维持。取下两颗心应恢复基础等级。

## 1.20.1 验证

- `./scripts/mod.sh 1.20.1 build galgameProbeJar -PgalgameProbe --offline`、`python3 scripts/verify-artifact.py 1.20.1` 和 `npm run wiki:build` 通过。已核对发行 JAR 中的槽位定义、玩家槽位分配及离线手册正文。构建日志为 `.local/pinkki-four-build.log` 和 `.local/pinkki-four-wiki.log`。
- Curios 5.14.1 独立无头服务端通过上述验收场景并正常停服，结果见 `.local/guaba-compat-tests/1796280339901733000/matrix-results.json`。客户端界面待人工验收。
- 两个 HMCL 实例安装成功，安装包 SHA256 均与受测发行包一致。部署回执为 `.local/hmcl/deployments/20261203-144608-299682/receipt.json`。两个实例的资源包和现有测试世界的数据包已同步，回执为 `.local/hmcl/hot-sync/20261203-144638-943051/receipt.json`。

## 移植

| 目标 | 状态 | 说明 |
| --- | --- | --- |
| 1.21.1 NeoForge | 已移植 | [0.1.3 构建、无头验证及未测范围](2026-12-27-port-1.21.1.md) |
| 1.19.1 Forge | 待适配/验证 | 随粉饰接入核对玩家默认四格及佩戴效果 |
