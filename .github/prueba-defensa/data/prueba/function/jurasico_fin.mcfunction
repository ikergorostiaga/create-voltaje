execute as @e[type=item,x=-22,y=-62,z=-10,dx=94,dy=24,dz=56] run say se ha caido
# las semillas de la hierba no cuentan
kill @e[type=item,nbt={Item:{id:"minecraft:wheat_seeds"}}]
kill @e[type=item,nbt={Item:{id:"voltaje_cocina:semillas_tomate"}}]
kill @e[type=item,nbt={Item:{id:"voltaje_cocina:semillas_lechuga"}}]
kill @e[type=item,nbt={Item:{id:"voltaje_cocina:cebolla"}}]
kill @e[type=item,nbt={Item:{id:"voltaje_cocina:arroz"}}]
execute unless entity @e[type=item,x=-22,y=-62,z=-10,dx=94,dy=24,dz=56] run say OK no se cae nada al poner el parque
execute if entity @e[type=item,x=-22,y=-62,z=-10,dx=94,dy=24,dz=56] run say FALLO no se cae nada al poner el parque: @e[type=item]
execute if block 0 -58 44 voltaje_jurasico:hoja_puerta run say OK la puerta del parque se monta sola
execute unless block 0 -58 44 voltaje_jurasico:hoja_puerta run say FALLO la puerta del parque se monta sola
execute if block -4 -58 7 voltaje:pieza_gigante run say OK y la incubadora también
execute unless block -4 -58 7 voltaje:pieza_gigante run say FALLO y la incubadora también
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -48 -60 -48 58 -58 48 air
fill -48 -57 -48 58 -55 48 air
fill -48 -54 -48 58 -52 48 air
fill -48 -51 -48 58 -49 48 air
fill -48 -48 -48 58 -46 48 air
fill -48 -45 -48 58 -43 48 air
fill -48 -42 -48 58 -40 48 air
execute store success score cr prueba run place structure voltaje_jurasico:parque_abandonado 8 -61 8
execute if score cr prueba matches 1 run say OK el juego sabe poner la estructura parque_abandonado
execute unless score cr prueba matches 1 run say FALLO el juego sabe poner la estructura parque_abandonado
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -48 -60 -48 58 -58 48 air
fill -48 -57 -48 58 -55 48 air
fill -48 -54 -48 58 -52 48 air
fill -48 -51 -48 58 -49 48 air
fill -48 -48 -48 58 -46 48 air
fill -48 -45 -48 58 -43 48 air
fill -48 -42 -48 58 -40 48 air
execute store success score cr prueba run place structure voltaje_jurasico:yacimiento 8 -61 8
execute if score cr prueba matches 1 run say OK el juego sabe poner la estructura yacimiento
execute unless score cr prueba matches 1 run say FALLO el juego sabe poner la estructura yacimiento
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -48 -60 -48 58 -58 48 air
fill -48 -57 -48 58 -55 48 air
fill -48 -54 -48 58 -52 48 air
fill -48 -51 -48 58 -49 48 air
fill -48 -48 -48 58 -46 48 air
fill -48 -45 -48 58 -43 48 air
fill -48 -42 -48 58 -40 48 air
fill -48 -60 -8 86 -58 50 air
fill -48 -57 -8 86 -55 50 air
fill -48 -54 -8 86 -52 50 air
fill -48 -51 -8 86 -49 50 air
fill -48 -48 -8 86 -46 50 air
fill -48 -45 -8 86 -43 50 air
fill -48 -42 -8 86 -40 50 air
fill -48 -61 -48 86 -61 48 grass_block
fill -48 -63 -48 86 -62 48 dirt
fill -48 -64 -48 86 -64 48 bedrock
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
schedule function prueba:gusano 2s
