ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
gamemode survival @a
time set 4000
data modify block 3 -60 10 Quiero set value 0b
kill @e[type=voltaje_cocina:cliente]
kill @e[type=voltaje_cocina:robot_camarero]
kill @e[type=item]
data modify block -4 -60 -1 Plato0 set value {}
data modify block -4 -60 -1 Plato1 set value {}
data modify block -4 -60 -1 Plato2 set value {}
data modify block -4 -60 -1 Plato3 set value {}
data modify block -4 -60 -1 Plato4 set value {}
data modify block -4 -60 -1 Plato5 set value {}
data modify block -2 -60 -1 Plato0 set value {}
data modify block -2 -60 -1 Plato1 set value {}
data modify block -2 -60 -1 Plato2 set value {}
data modify block -2 -60 -1 Plato3 set value {}
data modify block -2 -60 -1 Plato4 set value {}
data modify block -2 -60 -1 Plato5 set value {}
data modify block 0 -60 -1 Plato0 set value {}
data modify block 0 -60 -1 Plato1 set value {}
data modify block 0 -60 -1 Plato2 set value {}
data modify block 0 -60 -1 Plato3 set value {}
data modify block 0 -60 -1 Plato4 set value {}
data modify block 0 -60 -1 Plato5 set value {}
data modify block 2 -60 -1 Plato0 set value {}
data modify block 2 -60 -1 Plato1 set value {}
data modify block 2 -60 -1 Plato2 set value {}
data modify block 2 -60 -1 Plato3 set value {}
data modify block 2 -60 -1 Plato4 set value {}
data modify block 2 -60 -1 Plato5 set value {}
data modify block 4 -60 -1 Plato0 set value {}
data modify block 4 -60 -1 Plato1 set value {}
data modify block 4 -60 -1 Plato2 set value {}
data modify block 4 -60 -1 Plato3 set value {}
data modify block 4 -60 -1 Plato4 set value {}
data modify block 4 -60 -1 Plato5 set value {}
tp @a -8.5 -60 -4.9 180 42
item replace entity @a hotbar.0 with voltaje_cocina:cuchillo
item replace entity @a hotbar.1 with voltaje_cocina:tomate 8
item replace entity @a hotbar.2 with voltaje_cocina:pan_cortado
item replace entity @a hotbar.3 with voltaje_cocina:carne_burger
item replace entity @a hotbar.4 with voltaje_cocina:queso_lonchas
item replace entity @a hotbar.5 with voltaje_cocina:lechuga_troceada
item replace entity @a hotbar.6 with voltaje_cocina:tomate_rodajas 4
item replace entity @a hotbar.7 with voltaje_cocina:plato 4
schedule function escena:e717a 12s
