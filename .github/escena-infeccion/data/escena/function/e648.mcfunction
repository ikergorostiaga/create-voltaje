ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode spectator @a
execute as @a run voltaje_infeccion laboratorio mira 23.4 7.8 19.6 32 4.2 26
schedule function escena:e648a 4s
