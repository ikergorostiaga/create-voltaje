ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode spectator @a
time set 4000
kill @e[type=voltaje_enjambre:hija]
kill @e[type=voltaje_enjambre:rival]
kill @e[type=voltaje_enjambre:cria]
kill @e[type=voltaje_enjambre:base_andante]
execute as @a run voltaje_enjambre ser @s alien ya
voltaje_enjambre colmena 86 -60 -26
tp @a 86.5 -45 0.5 180 32
schedule function escena:e789a 7s
