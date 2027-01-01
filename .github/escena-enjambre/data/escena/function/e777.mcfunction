ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
time set 4000
tp @a 0.5 -60 6.5 180 5
item replace entity @a hotbar.0 with voltaje_enjambre:semilla_nanites
schedule function escena:e777a 3s
