voltaje_cromo ritmo 8
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
gamemode survival @a
summon voltaje_cromo:moto_neon -20.5 -60 -31.5 {Energia:260000,Color:9,Rotation:[-90f,0f]}
tp @a -20.5 -60 -29.9 180 32
say ESCENA 466
schedule function escena:e467 22s
