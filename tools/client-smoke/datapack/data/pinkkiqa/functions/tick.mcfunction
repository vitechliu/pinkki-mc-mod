# Single-player fixture. Hotbar slots are one-based in the instructions.
execute as @a[tag=!pkqa_ready,nbt={SelectedItemSlot:8}] at @s align xz positioned ~ 240 ~ run function pinkkiqa:stage
execute at @e[type=minecraft:marker,tag=pkqa_origin,limit=1] run tp @e[type=pinkkicore:white_saint_emperor,tag=pkqa_boss,limit=1] ~ ~1 ~8 180 0
execute as @a[tag=pkqa_ready,tag=!pkqa_bench_view,nbt={SelectedItemSlot:8}] at @e[type=minecraft:marker,tag=pkqa_origin,limit=1] run tp @s ~ ~ ~ 0 21
execute as @a[tag=pkqa_ready,tag=!pkqa_boss_view,nbt={SelectedItemSlot:7}] at @e[type=minecraft:marker,tag=pkqa_origin,limit=1] run tp @s ~ ~ ~ 0 0
execute as @a[tag=pkqa_ready,nbt={SelectedItemSlot:7}] run tag @s add pkqa_boss_view
execute as @a[tag=pkqa_ready,nbt={SelectedItemSlot:8}] run tag @s add pkqa_bench_view
execute at @e[type=minecraft:marker,tag=pkqa_origin,tag=!pkqa_checked,limit=1] if data block ~ ~ ~3 Inventory.Items[{Slot:2,id:"minecraft:mud",Count:1b}] run function pinkkiqa:processed
tag @a[tag=pkqa_bench_view,nbt=!{SelectedItemSlot:8}] remove pkqa_bench_view
tag @a[tag=pkqa_boss_view,nbt=!{SelectedItemSlot:7}] remove pkqa_boss_view
