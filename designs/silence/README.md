# 默感

打开 `review.html` 可旋转、缩放并检查各个方向。Blockbench 工程为 `silence_mo_gan.bbmodel`。默感沿用 Slim 人形的六个基础部件，无覆盖层，地面为 Y=0，模型高 32 像素，正面朝 -Z。游戏内的缓步、待机和转头由原版人形模型驱动。

沉默之核和无声之刃使用 16 像素物品贴图，刀的手持模型由原版 handheld 模板按短刀轮廓挤出。默感瓜巴龙保留普通宠物骨骼，采用炭黑色身体和灰色背鬃，可在 [瓜巴龙审阅器](../guaba-dragon/review.html) 的外观菜单选择「默感」，实际使用待机和行走动作。

从仓库根目录运行 `python3 designs/guaba-dragon/generate.py`，然后在有 Pillow 的 Python 环境运行 `python3 designs/silence/generate.py`，即可重新生成工程、审阅器、游戏贴图与 Wiki 图标。
