time set 17500
execute as @e[tag=diana] at @s positioned ~-4 ~ ~-22 positioned over motion_blocking_no_leaves run tp @s ~ ~ ~
execute at @e[tag=diana] run tp @a ~40 ~12 ~44 facing ~ ~22 ~
say ESCENA 16
schedule function escena:rayo 6s
schedule function escena:e17 24s
