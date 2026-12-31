ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
item replace entity @a armor.head with voltaje_espacio:casco_espacial
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales
voltaje_espacio venus ir @a[limit=1] ciudad 0 0.1 -3
execute in voltaje_espacio:venus at @a run summon voltaje_espacio:globo_venusiano ~ ~0.2 ~ {Tags:["foto"],Energia:400000}
schedule function escena:e596a 4s
