time set 18000
gamemode spectator @a
execute at @e[tag=casa] run data merge block ~ ~ ~ {Energia:10000000,Solo:0b}
execute at @e[tag=casa] run tp @a ~3.5 ~ ~-10 facing ~0.5 ~3.4 ~0.5
execute at @e[tag=casa] run setblock ~3 ~ ~ air
schedule function escena:e347b 50s
