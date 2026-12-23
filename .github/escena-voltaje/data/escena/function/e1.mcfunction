execute at @e[tag=ancla] run data merge block ~ ~ ~ {Energy:50000,Modo:0,Zoom:1}
execute at @e[tag=ancla] run tp @a ~2.2 ~ ~2.2 135 22
say ESCENA 1
schedule function escena:e2 14s
