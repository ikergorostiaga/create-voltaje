ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
gamemode survival @a
tp @a -3.5 -60 -4.9 180 42
item replace entity @a hotbar.0 with voltaje_cocina:sarten
item replace entity @a hotbar.1 with voltaje_cocina:patatas_cortadas
item replace entity @a hotbar.2 with voltaje_cocina:cebolla_picada
item replace entity @a hotbar.3 with egg
item replace entity @a hotbar.4 with voltaje_cocina:plato 4
item replace entity @a hotbar.5 with voltaje_cocina:recetario
schedule function escena:e718a 5s
