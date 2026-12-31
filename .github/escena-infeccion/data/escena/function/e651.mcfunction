ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode spectator @a
voltaje_infeccion laboratorio en 9 5 15 voltaje_infeccion foco 700
execute as @a run voltaje_infeccion laboratorio mira 17 8.4 19.6 9.5 5.4 15.5
schedule function escena:e651a 5s
