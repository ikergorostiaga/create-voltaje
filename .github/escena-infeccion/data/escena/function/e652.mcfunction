ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode survival @a
execute as @a run voltaje_infeccion laboratorio mira 24.5 19 23.5 24 20 14
voltaje_infeccion contagiar @a 62
item replace entity @a hotbar.0 with voltaje_infeccion:escaner_biologico[voltaje:energia=100000]
schedule function escena:e652a 4s
