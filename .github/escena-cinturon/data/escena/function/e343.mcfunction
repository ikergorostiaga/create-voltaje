gamemode creative @a
clear @a
effect clear @a
time set 3500
execute at @e[tag=casa] run tp @a ~0.5 ~ ~-3.4 facing ~0.5 ~0.4 ~-0.5
say ESCENA 343
schedule function escena:e344 30s
