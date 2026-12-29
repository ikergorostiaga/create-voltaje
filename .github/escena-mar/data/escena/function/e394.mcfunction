gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
time set 3000
summon voltaje_defensa:pirata -3 -54 -10 {NoAI:1b,Variante:0,Rotation:[180f,0f]}
summon voltaje_defensa:pirata -0.8 -54 -10.4 {NoAI:1b,Variante:2,Rotation:[180f,0f]}
summon voltaje_defensa:pirata 1.4 -54 -10 {NoAI:1b,Variante:1,Rotation:[180f,0f]}
tp @a -0.8 -52.3 -14.6 facing -0.8 -53 -10
say ESCENA 394
schedule function escena:e395 12s
