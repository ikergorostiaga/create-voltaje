ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode spectator @a
kill @e[type=!player]
summon voltaje_infeccion:paciente_cero 0 220 -6 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}
tp @a 5 222.4 3 facing 0 222.6 -6
schedule function escena:e657a 6s
