gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
summon voltaje_defensa:balandra_pirata -60 -56 -60 {NoAI:1b,Rotation:[90f,0f]}
tp @a -66 -51.5 -73 facing -61 -51.8 -60
say ESCENA 392
schedule function escena:e393 12s
