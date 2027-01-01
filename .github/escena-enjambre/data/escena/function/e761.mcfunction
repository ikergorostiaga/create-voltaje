ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s nuevo
execute as @a run voltaje_enjambre ser @s alien ya
time set 4000
tp @a 43.8 -60 -2.5 20 12
item replace entity @a hotbar.0 with voltaje_enjambre:semilla_nanites
item replace entity @a hotbar.1 with voltaje_enjambre:nanites
item replace entity @a hotbar.2 with voltaje_enjambre:aleacion_viva
item replace entity @a hotbar.3 with voltaje_enjambre:capsula_estrellada
item replace entity @a hotbar.4 with iron_ingot
schedule function escena:e761a 4s
