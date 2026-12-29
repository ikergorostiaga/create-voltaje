gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
time set 6000
summon voltaje_defensa:galeon_pirata -60 -56 -60 {Rotation:[90f,0f]}
tp @a -62 -48 -84 facing -61 -52 -60
schedule function escena:e396b 3s
say ESCENA 396
schedule function escena:e397 20s
