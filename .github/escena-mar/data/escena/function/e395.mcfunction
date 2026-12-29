gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
time set 12700
summon voltaje_defensa:balandra_pirata 0 -56 -46 {Rotation:[90f,0f],PersistenceRequired:1b}
summon voltaje_defensa:soldado_robot 0 -54 -11 {NoAI:1b}
tp @a 14 -46 -20 facing -2 -51 -38
say ESCENA 395
schedule function escena:e396 26s
