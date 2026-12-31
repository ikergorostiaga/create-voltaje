ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
gamemode spectator @a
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
data modify block 3 -60 10 Quiero set value 1b
summon voltaje_cocina:robot_camarero -2.5 -60 1.5 {Energia:60000,Color:9}
summon voltaje_cocina:robot_camarero 2.5 -60 1.5 {Energia:60000,Color:3}
tp @a -17 -46 24 facing 0 -60 2
schedule function escena:e711_s 3s
schedule function escena:e711a 6s
