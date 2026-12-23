# el rayo orbital de Defensa, de día y a la altura de los ojos, en un claro
gamemode spectator @a
fill -20 220 -20 20 222 20 air
execute at @e[tag=ancla] positioned ~2 ~ ~-34 positioned over motion_blocking_no_leaves run summon marker ~ ~ ~ {Tags:["diana"]}
execute at @e[tag=diana] run fill ~-20 ~ ~-20 ~19 ~19 ~19 air
execute at @e[tag=diana] run fill ~-20 ~-3 ~-20 ~19 ~-2 ~19 dirt
execute at @e[tag=diana] run fill ~-20 ~-1 ~-20 ~19 ~-1 ~19 grass_block
execute at @e[tag=diana] run tp @a ~17 ~5 ~18 facing ~ ~8 ~
execute at @e[tag=diana] run summon husk ~5 ~ ~3 {NoAI:1b,Tags:["blanco"]}
execute at @e[tag=diana] run summon husk ~-7 ~ ~2 {NoAI:1b,Tags:["blanco"]}
execute at @e[tag=diana] run summon husk ~-12 ~ ~-6 {NoAI:1b,Tags:["blanco"]}
say ESCENA 14
schedule function escena:rayo 5s
schedule function escena:e15 26s
