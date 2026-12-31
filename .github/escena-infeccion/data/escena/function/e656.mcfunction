ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode spectator @a
kill @e[type=!player]
summon voltaje_infeccion:mutante 0 220 -6 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}
tp @a 4.5 222 2.5 facing 0 222.2 -6
schedule function escena:e656a 4s
