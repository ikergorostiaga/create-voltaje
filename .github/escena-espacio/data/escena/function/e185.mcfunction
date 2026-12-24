execute at @e[tag=b,limit=1] run tp @a ~-3.6 ~ ~0.5 -90 5
execute at @e[tag=b,limit=1] run data merge block ~-2 ~ ~-1 {Modo:1}
say ESCENA 185
schedule function escena:e186 14s
