ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
execute as @a run voltaje_heroe traje @s nada
kill @e[tag=bicho]
kill @e[type=voltaje_heroe:centinela]
gamemode survival @a
time set 4000
tp @a 0.5 -60 6.5 180 5
item replace entity @a hotbar.0 with voltaje_heroe:plataforma_montaje
item replace entity @a hotbar.1 with voltaje_heroe:traje_clasico
item replace entity @a hotbar.2 with voltaje_heroe:modulo_unirrayo
item replace entity @a hotbar.3 with voltaje_heroe:central_emergencias
schedule function escena:e754a 3s
