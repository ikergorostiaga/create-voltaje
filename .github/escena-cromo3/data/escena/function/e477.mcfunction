voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
gamemode survival @a
summon voltaje_espacio:nave_minera -30.5 -60 -31.5 {Energia:400000,Rotation:[-90f,0f]}
tp @a -30.5 -60 -28.3 180 10
say ESCENA 477
schedule function escena:e478 38s
