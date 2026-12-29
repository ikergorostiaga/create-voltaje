gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
time set 12700
summon voltaje_defensa:galeon_pirata -60 -56 -60 {NoAI:1b,Rotation:[90f,0f]}
tp @a -66 -51 -80 facing -60 -51 -60
schedule function escena:e393b 5s
say ESCENA 393
schedule function escena:e394 18s
