ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode spectator @a
kill @e[type=!player]
summon voltaje_infeccion:mutante -8 220 -4
summon iron_golem 4 220 4
summon iron_golem 7 220 4
summon iron_golem 10 220 4
tp @a 1 226 16 facing 0 221 0
schedule function escena:e658a 2s
