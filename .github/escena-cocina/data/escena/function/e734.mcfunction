ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
gamemode survival @a
time set 4000
tp @a 0.5 -60 9.5 180 5
item replace entity @a hotbar.0 with voltaje_cocina:encimera
item replace entity @a hotbar.1 with voltaje_cocina:cocina_electrica
item replace entity @a hotbar.2 with voltaje_cocina:caja_registradora
item replace entity @a hotbar.3 with voltaje_cocina:robot_cocinero
schedule function escena:e734a 3s
