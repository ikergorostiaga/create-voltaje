execute if block -15 -54 9 voltaje:neon_magenta[encendido=true] run say OK los neones de las guaridas siguen encendidos sin batería
execute unless block -15 -54 9 voltaje:neon_magenta[encendido=true] run say FALLO los neones de las guaridas siguen encendidos sin batería
execute if entity @e[type=voltaje_cromo:cirujano] run say OK y el cirujano sigue en su sitio
execute unless entity @e[type=voltaje_cromo:cirujano] run say FALLO y el cirujano sigue en su sitio
execute as @e[type=item,x=-22,y=-62,z=-10,dx=110,dy=26,dz=52] run say se ha caido
# las semillas de la hierba no cuentan
kill @e[type=item,nbt={Item:{id:"minecraft:wheat_seeds"}}]
kill @e[type=item,nbt={Item:{id:"voltaje_cocina:semillas_tomate"}}]
kill @e[type=item,nbt={Item:{id:"voltaje_cocina:semillas_lechuga"}}]
kill @e[type=item,nbt={Item:{id:"voltaje_cocina:cebolla"}}]
kill @e[type=item,nbt={Item:{id:"voltaje_cocina:arroz"}}]
execute unless entity @e[type=item,x=-22,y=-62,z=-10,dx=110,dy=26,dz=52] run say OK no se cae nada al poner los edificios
execute if entity @e[type=item,x=-22,y=-62,z=-10,dx=110,dy=26,dz=52] run say FALLO no se cae nada al poner los edificios: @e[type=item]
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -20 -60 -8 86 -55 40 air
fill -20 -54 -8 86 -49 40 air
fill -20 -48 -8 86 -43 40 air
fill -20 -42 -8 86 -38 40 air
execute store success score cr prueba run place structure voltaje_cromo:clinica 30 -61 10
execute if score cr prueba matches 1 run say OK el juego sabe poner la estructura clinica
execute unless score cr prueba matches 1 run say FALLO el juego sabe poner la estructura clinica
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -20 -60 -30 86 -55 20 air
fill -20 -54 -30 86 -49 20 air
fill -20 -48 -30 86 -43 20 air
fill -20 -42 -30 86 -38 20 air
fill -20 -60 21 86 -55 50 air
fill -20 -54 21 86 -49 50 air
fill -20 -48 21 86 -43 50 air
fill -20 -42 21 86 -38 50 air
execute store success score cr prueba run place structure voltaje_cromo:guarida_neon 30 -61 10
execute if score cr prueba matches 1 run say OK el juego sabe poner la estructura guarida_neon
execute unless score cr prueba matches 1 run say FALLO el juego sabe poner la estructura guarida_neon
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -20 -60 -30 86 -55 20 air
fill -20 -54 -30 86 -49 20 air
fill -20 -48 -30 86 -43 20 air
fill -20 -42 -30 86 -38 20 air
fill -20 -60 21 86 -55 50 air
fill -20 -54 21 86 -49 50 air
fill -20 -48 21 86 -43 50 air
fill -20 -42 21 86 -38 50 air
execute store success score cr prueba run place structure voltaje_cromo:guarida_oxido 30 -61 10
execute if score cr prueba matches 1 run say OK el juego sabe poner la estructura guarida_oxido
execute unless score cr prueba matches 1 run say FALLO el juego sabe poner la estructura guarida_oxido
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -20 -60 -30 86 -55 20 air
fill -20 -54 -30 86 -49 20 air
fill -20 -48 -30 86 -43 20 air
fill -20 -42 -30 86 -38 20 air
fill -20 -60 21 86 -55 50 air
fill -20 -54 21 86 -49 50 air
fill -20 -48 21 86 -43 50 air
fill -20 -42 21 86 -38 50 air
fill -20 -61 -30 86 -61 50 grass_block
fill -20 -63 -30 86 -62 50 dirt
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
schedule function prueba:ciudad 2s
