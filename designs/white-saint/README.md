# 小白与白圣帝君

打开 [review.html](review.html) 可离线旋转、缩放或切换视角。选择小白后拖动血量滑块查看由白至黑的变化。选择白圣帝君可播放两种线条动画，也可以暂停并拖动时间轴。

[小白工程](little_white_rat.bbmodel)使用六块纯白的头、躯干和四肢，双脚固定。[白圣帝君工程](white_saint_emperor.bbmodel)使用八束不同粗细和倾角的闭合白线，每束由十八段连接。常态扭动每 3.2 秒循环，疯狂扭动每 0.8 秒循环，振幅也随之增大。位移、粒子和碰撞由实体控制。

模型以 16 单位为一格，脚底 Y=0，正面朝负 Z。使用装有 GeckoLib 插件的 Blockbench 打开工程。在仓库根目录用安装 Pillow 的 Python 运行 `python3 designs/white-saint/generate.py`，可重新生成工程、离线审阅页、两种物品图标及 1.20.1 已接入的几何、动画与贴图。生成参数集中在该脚本中。
