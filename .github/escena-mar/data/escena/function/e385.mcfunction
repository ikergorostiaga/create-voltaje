gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
summon voltaje_defensa:barco_guerra -60 -56 -60 {Energia:1500000,Balas:900,Pesada:40,Rotation:[90f,0f]}
tp @a -77 -53 -68 facing -62 -53.4 -60
say ESCENA 385
schedule function escena:e386 12s
