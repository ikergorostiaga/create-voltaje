gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
summon voltaje_defensa:galeon_pirata -60 -56 -60 {NoAI:1b,Rotation:[90f,0f]}
tp @a -62 -49 -82 facing -61 -49.5 -60
say ESCENA 390
schedule function escena:e391 14s
