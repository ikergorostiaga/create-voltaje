execute in voltaje_espacio:marte run data get block -42 289 -42 Avance
execute in voltaje_espacio:marte store result score #q prueba run data get block -42 289 -42 Avance
execute if score #q prueba matches 120.. run say OK el terraformador va creciendo
execute unless score #q prueba matches 120.. run say FALLO el terraformador va creciendo
execute in voltaje_espacio:marte store result score #q prueba run fill -52 288 -52 -32 288 -32 dirt replace grass_block
execute if score #q prueba matches 60.. run say OK y deja hierba
execute unless score #q prueba matches 60.. run say FALLO y deja hierba
execute in voltaje_espacio:marte if biome -42 289 -42 voltaje_espacio:marte_verde run say OK y el bioma cambia
execute in voltaje_espacio:marte unless biome -42 289 -42 voltaje_espacio:marte_verde run say FALLO y el bioma cambia
execute if entity @e[tag=tverde,nbt={Health:20.0f}] run say OK junto al terraformador se respira
execute unless entity @e[tag=tverde,nbt={Health:20.0f}] run say FALLO junto al terraformador se respira
execute in voltaje_espacio:marte store result score #q prueba run data get block -42 289 -42 Bio
execute in voltaje_espacio:marte store result score #r prueba run data get block -42 289 -42 Energia
execute if score #q prueba matches ..1450 if score #r prueba matches ..1500000 run say OK gastando energía, agua y plantas
execute unless score #q prueba matches ..1450 run say FALLO gastando energía, agua y plantas
execute in voltaje_espacio:marte run setblock -41 295 -41 air
execute in voltaje_espacio:marte if block -42 289 -42 air if block -43 290 -43 air run say OK y se rompe todo de una vez
execute in voltaje_espacio:marte unless block -42 289 -42 air run say FALLO y se rompe todo de una vez
