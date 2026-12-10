# 瓜巴中子态素压缩机

Forge 1.20.1 的独立功能方块。可旋转查看机身、俯视进料口，并在同一页对照两种成品。[离线模型审阅](review.html) · [可编辑 Blockbench 工程](guaba_neutron_compressor.bbmodel)

## 压缩配方

| 单批原料 | 成品 |
| --- | --- |
| 1000 个瓜巴（`pinkkicore:guaba`） | 1 个已有的瓜巴之魂（`pinkkicore:guaba_soul`） |
| 1000 个粉红锭（`pinkkicore:pink_ingot`） | 1 个新材料粉红奇点（`pinkkicore:pink_singularity`） |

瓜巴压缩提供瓜巴之魂的另一种获取途径，保留白圣帝君已有掉落。粉红奇点采用 32×32 透明像素图，暗莓色中心外绕一圈倾斜的粉白光带。物品定位为可堆叠材料，每组 64 个。[粉红奇点贴图](pink_singularity.png)

## 玩家操作与结算

- 右键打开机器。左侧为普通输入槽，中间显示当前原料图标、累计数量和目标（例如「粉红锭 960 / 1000」），右侧为只取出的成品槽。第一份投入的原料确定本批配方。
- 可分次投料。放入 15 组、每组 64 个瓜巴后累计 960 个；再放入一组，其中 40 个补足本批，产出 1 个瓜巴之魂，其余 24 个留作下一批。原料未满时只接受同种原料，瓜巴与粉红锭分别结算。
- 设计采用满额立即压缩，无燃料和供能槽。若成品槽已满或放着另一种成品，保留 1000 / 1000，界面提示「请取出成品」。腾出位置后一次性生成成品并结清本批。相同成品可以在堆叠上限内合并。
- 未结算批次可按「退料」按原数量取回。先放入背包，剩余按正常堆叠掉在玩家脚边。存档保存输入槽、原料种类、累计数与成品槽；拆机时原样退还槽内物品和未结算原料。
- 自动化从顶部接收与手动投料相同的原料，底部仅提取成品。多人及漏斗操作统一由服务端结算，同一批只出一次成品。

**机器合成**　普通工作台四角放黑曜石，四条边中间放红石粉，中心放瓜巴，产出 1 台。

## 机身与参考

模型占一格，底面 Y=0，北面（−Z）为带压力表的正面。放置时正面朝玩家，四向旋转，以整格作为选取和碰撞范围。浅皮色导柱连接上下两层土黄棕瓜皮机壳，两块压模之间留出可从正面看到的空隙。上梁镶有瓜瓤红横条，顶盖有进料口和瓜片铭牌，底部为成品抽屉。模型采用静态 Java 方块格式，读数由机器界面呈现。

参考本地 Re:Avaritia 的 1.20.1 源码快照 `c8c086caff2b`。其基础压缩机使用有正面仪表和独立顶面的机箱，方块实体分别保存投入材料、累积数与产物槽。本稿借鉴分批投入的交互和机器面的分工，重新绘制贴图与几何，配方与物品仅使用 PinkkiCore 命名空间。参考实现见[方块实体](https://github.com/Nova-Committee/Re-Avaritia/blob/c8c086caff2b9018ac0f8257d2dc80675861468b/src/main/java/committee/nova/mods/avaritia/common/tile/NeutronCompressorTile.java)及[基础机箱模型](https://github.com/Nova-Committee/Re-Avaritia/blob/c8c086caff2b9018ac0f8257d2dc80675861468b/src/main/resources/assets/avaritia/models/block/machine/compressor/neutron_compressor.json)。

## 资产与复现

在有 Pillow 的 Python 环境运行 `python3 designs/guaba-neutron-compressor/generate.py`，再运行 `python3 designs/guaba-neutron-compressor/validate.py`。源工程内嵌 64×64 纹理，方块和奇点另有独立的 Java 模型 JSON 与 PNG。审阅页内嵌同一份方块几何、纹理和四个配方图标，可离线拖动旋转、滚轮缩放或切换五个视角。

1.20.1 游戏资产位于 `versions/1.20.1/src/main/resources/`。修改模型后同步模型、贴图和 Wiki 图标。
