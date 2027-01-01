ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode spectator @a
time set 12700
kill @e[type=voltaje_enjambre:cazador]
voltaje_enjambre colmena 86 -60 -26
tp @a 86.5 -45 0.5 180 32
schedule function escena:e773a 7s
