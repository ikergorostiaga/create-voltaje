ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode survival @a
kill @e[type=!player]
summon voltaje_infeccion:paciente_cero 0 220 -12
tp @a 0 220 6 facing 0 222 -12
schedule function escena:e659a 2s
