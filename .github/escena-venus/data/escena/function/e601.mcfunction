ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
execute in minecraft:overworld run tp @a 0.5 -60 0.5 0 0
item replace entity @a hotbar.0 with voltaje_espacio:placa_termica
item replace entity @a hotbar.1 with voltaje_espacio:cabrestante
item replace entity @a hotbar.2 with voltaje_espacio:corazon_ciudad
item replace entity @a hotbar.3 with voltaje_espacio:globo_venusiano
schedule function escena:e601a 4s
