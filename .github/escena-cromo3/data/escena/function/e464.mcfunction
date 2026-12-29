voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
time set 14200
summon voltaje_cromo:moto_neon -3.5 -60 -31.0 {Energia:260000,Color:2,Rotation:[-60f,0f]}
summon voltaje_cromo:moto_neon 0.5 -60 -31.0 {Energia:260000,Color:9,Rotation:[-60f,0f]}
summon voltaje_cromo:moto_neon 4.5 -60 -31.0 {Energia:260000,Color:1,Rotation:[-60f,0f]}
summon voltaje_cromo:moto_neon -0.5 -60 -27.6 {Energia:260000,Color:14,Rotation:[-75f,0f],Passengers:[{id:"voltaje_cromo:pandillero",PersistenceRequired:1b,NoAI:1b,Banda:1,Clase:1},{id:"voltaje_cromo:voluntario",PersistenceRequired:1b,NoAI:1b}]}
gamemode spectator @a
tp @a 1.6 -60 -26.2 facing 0.6 -61.02 -31
say ESCENA 464
schedule function escena:e465 7s
