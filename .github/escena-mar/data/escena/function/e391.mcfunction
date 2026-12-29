gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
summon voltaje_defensa:galeon_pirata -60 -56 -60 {NoAI:1b,Rotation:[90f,0f]}
tp @a -43 -46 -73 facing -57 -50 -60
say ESCENA 391
schedule function escena:e392 12s
