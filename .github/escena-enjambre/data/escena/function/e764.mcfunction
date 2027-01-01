ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s humano
time set 4000
tp @a 0.5 -60 6.5 180 5
item replace entity @a hotbar.0 with voltaje_enjambre:semilla_nanites
item replace entity @a hotbar.1 with voltaje_enjambre:nanites
schedule function escena:e764a 3s
