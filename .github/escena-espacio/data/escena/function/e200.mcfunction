gamemode spectator @a
clear @a
time set 3500
execute in voltaje_espacio:marte positioned 0 0 0 positioned over motion_blocking run tp @a ~ ~12 ~ 45 12
say ESCENA 200
schedule function escena:e201 17s
