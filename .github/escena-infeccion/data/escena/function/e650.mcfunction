ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode spectator @a
execute as @a run voltaje_infeccion laboratorio mira 16.4 8.4 21.6 9.6 5.6 14.6
schedule function escena:e650a 4s
