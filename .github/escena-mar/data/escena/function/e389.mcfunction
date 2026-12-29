gamemode creative @a
clear @a
effect clear @a
kill @e[type=!player]
summon voltaje_defensa:barco_guerra -60 -56 -60 {Energia:1500000,Balas:900,Pesada:40,Rotation:[45f,0f]}
tp @a -60 -50 -60 45 5
schedule function escena:e389b 1s
say ESCENA 389
schedule function escena:e390 24s
