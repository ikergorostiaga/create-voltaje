voltaje_cromo ritmo 8
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
summon voltaje_cromo:moto_neon -24.5 -60 -30.5 {Energia:260000,Color:1,Rotation:[-90f,0f],Passengers:[{id:"voltaje_cromo:pandillero",PersistenceRequired:1b,Banda:1,Clase:1}]}
summon voltaje_cromo:pandillero 6.5 -60 -30.5 {PersistenceRequired:1b,NoAI:1b,Banda:0,Clase:0,Health:500f,attributes:[{id:"minecraft:generic.max_health",base:500.0d}],Rotation:[90f,0f]}
gamemode spectator @a
tp @a 3 -50 -15 facing 1 -61.62 -31
say ESCENA 467
schedule function escena:e468 20s
