# 常昼平原地面与衔尾蛇战斗声音

变更 ID 为 `2026-12-11-zone-floor-and-sound`。1.20.1 Forge，Git 参照为 `76fb05c`。

- 遗忘碎块沿用 16×16 方块纹理，改用暖白底与浅青矿纹。纹理边界的矿带可连续平铺。原图与新图的 8 位平均灰度分别为 140、237。生成器在 `designs/zone-series/generate.py`，游戏与 Wiki 使用同一张 PNG。
- `ZoneBoss` 与 `ZoneBolt` 使用十条单声道声音。蓄势和突进分开，转阶段先有甲壳开裂，最终阶段另在太空酱生成时播放重击和碎片落地。六刃在第 178 刻开始加速擦响，第 200 刻召龙时齐发。回收治愈、长啸、光炮发射与命中分别发声。程序以原音高播放，每项有中英文字幕。
- `designs/zone-series/generate-sounds.py` 从[附授权的分层素材](../../designs/zone-series/sound-sources/README.md)重建十条 48 kHz Vorbis。成品在 `assets/pinkkicore/sounds/zone/`。手册和 Wiki 的忘我界条目补了召龙前的听觉提示。
- 验收时可连续平铺遗忘碎块，分别在常昼和三阶段夜色看矿纹。依次听蓄势与冲刺、转阶段、六刃旋转与激发、回血、三发光炮及命中、长啸和最终碎甲。游戏内距离衰减、与音乐叠加的响度及昼夜视觉效果留待玩家实机验收。
- 1.20.1 发行包构建和资源校验通过。逐一比对 JAR 中的地面图、声音清单和十个 OGG，并核对所有字幕。Wiki 构建通过。18.26 秒试听文件从同一批 Vorbis 解码拼接，真峰值为 −2.6 dBTP。
- 1.21.1 NeoForge、1.19.1 Forge 均待适配与验证。移植时同步声音注册、播放位置、字幕、贴图和模型资源路径。
- 四阶段无头服务端探针通过后正常退出，结果见 `.local/workbench-tests/1796984550709328000/result.json`。clean、compat 安装回执为 `.local/hmcl/deployments/20261211-182302-430994/receipt.json`，实装包 SHA256 与探针所测发行包一致。两个实例及四个测试世界已热同步，见 `.local/hmcl/hot-sync/20261211-182337-286314/receipt.json`。
