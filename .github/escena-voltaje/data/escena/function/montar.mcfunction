# en un mundo normal: se busca un sitio en tierra firme y allí se pone la mesa, con una casa, árboles y gente alrededor
execute if entity @e[tag=ancla] run return run say MONTADO
summon armor_stand 0 200 0 {Tags:["busca"],Invulnerable:1b}
spreadplayers 0 0 0 30 false @e[tag=busca]
execute at @e[tag=busca] align xyz run summon marker ~0.5 ~ ~0.5 {Tags:["ancla"]}
kill @e[tag=busca]
execute at @e[tag=ancla] run fill ~-3 ~ ~-3 ~3 ~8 ~3 air
execute at @e[tag=ancla] run fill ~-3 ~-1 ~-3 ~3 ~-1 ~3 smooth_stone
execute at @e[tag=ancla] run setblock ~ ~ ~ voltaje:mesa_holografica
execute at @e[tag=ancla] positioned ~8 ~ ~4 positioned over motion_blocking run place template minecraft:village/plains/houses/plains_small_house_1 ~ ~-1 ~
execute at @e[tag=ancla] positioned ~-9 ~ ~-7 positioned over motion_blocking run place feature minecraft:oak
execute at @e[tag=ancla] positioned ~-6 ~ ~-10 positioned over motion_blocking run place feature minecraft:birch
execute at @e[tag=ancla] positioned ~5 ~ ~-9 positioned over motion_blocking run place feature minecraft:fancy_oak
execute at @e[tag=ancla] positioned ~-8 ~ ~6 positioned over motion_blocking run fill ~-3 ~-1 ~-2 ~2 ~-1 ~2 water
execute at @e[tag=ancla] positioned ~-3 ~ ~8 positioned over motion_blocking run setblock ~ ~ ~ chest
execute at @e[tag=ancla] positioned ~6 ~ ~-3 positioned over motion_blocking run summon cow ~ ~ ~ {NoAI:1b}
execute at @e[tag=ancla] positioned ~7 ~ ~-4 positioned over motion_blocking run summon sheep ~ ~ ~ {NoAI:1b}
execute at @e[tag=ancla] positioned ~-7 ~ ~-3 positioned over motion_blocking run summon husk ~ ~ ~ {NoAI:1b,PersistenceRequired:1b}
execute at @e[tag=ancla] positioned ~-5 ~ ~9 positioned over motion_blocking run summon husk ~ ~ ~ {NoAI:1b,PersistenceRequired:1b}
execute at @e[tag=ancla] positioned ~4 ~ ~7 positioned over motion_blocking run summon villager ~ ~ ~ {NoAI:1b}
fill -20 220 -20 20 220 20 smooth_stone
execute at @e[tag=ancla] run say SITIO
execute as @e[tag=ancla] at @s run tp @s ~ ~ ~
say MONTADO
