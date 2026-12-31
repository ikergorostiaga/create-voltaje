ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode survival @a
kill @e[type=!player]
tp @a 0 220 8 facing 0 221 0
voltaje_infeccion contagiar @a 30
schedule function escena:e660a 4s
