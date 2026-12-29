gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
summon voltaje_defensa:barco_guerra -60 -56 -60 {Energia:1500000,Balas:900,Pesada:40,Rotation:[90f,0f]}
tp @a -45 -46 -72 facing -60 -54 -60
say ESCENA 386
schedule function escena:e387 12s
