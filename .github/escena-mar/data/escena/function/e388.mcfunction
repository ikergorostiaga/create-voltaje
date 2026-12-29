gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
summon voltaje_defensa:barco_guerra -60 -56 -60 {Energia:1500000,Balas:900,Pesada:40,Rotation:[0f,0f]}
summon voltaje_defensa:balandra_pirata -60 -56 -28 {NoAI:1b,Rotation:[90f,0f]}
tp @a -74 -50 -70 facing -60 -54 -44
schedule function escena:e388b 5s
say ESCENA 388
schedule function escena:e389 18s
