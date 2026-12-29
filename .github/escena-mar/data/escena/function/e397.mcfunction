gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
time set 12850
data merge block 0 -54 0 {Oleada:8,Noche:5,Vida:200,Energy:200000,Dificultad:1}
data merge block -7 -52 -6 {Energy:40000}
data merge block 7 -52 -6 {Energy:40000}
setblock 0 -54 1 redstone_block
tp @a 17 -45 24 facing 0 -52 -8
say ESCENA 397
schedule function escena:e398 50s
