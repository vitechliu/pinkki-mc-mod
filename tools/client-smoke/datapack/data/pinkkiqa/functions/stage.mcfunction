gamemode creative @s
difficulty normal
time set day
fill ~-4 ~-1 ~-2 ~4 ~-1 ~11 minecraft:smooth_stone
summon minecraft:marker ~0.5 ~ ~0.5 {Tags:["pkqa_origin"]}
setblock ~ ~ ~3 pinkkicore:guaba_workbench{Inventory:{Size:3,Items:[{Slot:0,id:"pinkkicore:guaba",Count:1b},{Slot:1,id:"minecraft:dirt",Count:1b}]}}
summon pinkkicore:white_saint_emperor ~0.5 ~1 ~8.5 {Tags:["pkqa_boss"],PersistenceRequired:1b}
item replace entity @s hotbar.0 with pinkkicore:guide_book
item replace entity @s hotbar.1 with pinkkicore:counter_bracelet
tp @s ~0.5 ~ ~0.5 0 21
tag @s add pkqa_ready
say PKQA_STAGE_READY
