gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
summon voltaje_defensa:barco_guerra -20 -56 -70 {Energia:1500000,Balas:900,Pesada:40,Rotation:[90f,0f],Gas:1f,Timon:0f}
tp @a -62 -52 -84 facing -48 -54 -70
say ESCENA 387
schedule function escena:e388 16s
