execute at @e[tag=ancla] run data merge block ~ ~ ~ {Energy:50000,Modo:0,Zoom:2}
execute at @e[tag=ancla] run tp @a ~2 ~0.4 ~2 135 28
say ESCENA 3
schedule function escena:e4 12s
