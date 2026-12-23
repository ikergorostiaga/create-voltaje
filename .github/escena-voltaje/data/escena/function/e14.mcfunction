# el rayo orbital de Defensa, de día y a la altura de los ojos
gamemode spectator @a
execute at @e[tag=ancla] positioned ~2 ~ ~-34 positioned over motion_blocking_no_leaves run summon marker ~ ~ ~ {Tags:["diana"]}
execute at @e[tag=diana] run tp @a ~22 ~9 ~26 facing ~ ~9 ~
execute at @e[tag=diana] positioned ~5 ~ ~3 positioned over motion_blocking_no_leaves run summon husk ~ ~ ~ {NoAI:1b,Tags:["blanco"]}
execute at @e[tag=diana] positioned ~-7 ~ ~2 positioned over motion_blocking_no_leaves run summon husk ~ ~ ~ {NoAI:1b,Tags:["blanco"]}
execute at @e[tag=diana] positioned ~-12 ~ ~-6 positioned over motion_blocking_no_leaves run summon husk ~ ~ ~ {NoAI:1b,Tags:["blanco"]}
say ESCENA 14
schedule function escena:rayo 5s
schedule function escena:e15 26s
