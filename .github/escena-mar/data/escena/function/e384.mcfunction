gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
time set 2500
summon voltaje_defensa:barco_guerra -60 -56 -60 {Energia:1500000,Balas:900,Pesada:40,Rotation:[90f,0f]}
tp @a -57 -52.5 -76 facing -61 -53.6 -60
say ESCENA 384
schedule function escena:e385 14s
