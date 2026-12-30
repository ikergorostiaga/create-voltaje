execute in voltaje_espacio:orbita if block 3 128 1 voltaje_espacio:puerto_acoplamiento[facing=east] run say OK al recoger un módulo vuelve su puerto
execute in voltaje_espacio:orbita unless block 3 128 1 voltaje_espacio:puerto_acoplamiento[facing=east] run say FALLO al recoger un módulo vuelve su puerto
execute in voltaje_espacio:orbita if block 3 129 2 voltaje_espacio:casco_estacion run say OK y la pared
execute in voltaje_espacio:orbita unless block 3 129 2 voltaje_espacio:casco_estacion run say FALLO y la pared
execute in voltaje_espacio:orbita store result score #q prueba run execute if blocks 4 125 -2 14 131 4 4 145 -2 all
execute if score #q prueba matches 539 run say OK y del módulo no queda nada
execute unless score #q prueba matches 539 run say FALLO y del módulo no queda nada
execute in voltaje_espacio:orbita if block 11 129 19 air run say OK ni de los paneles solares
execute in voltaje_espacio:orbita unless block 11 129 19 air run say FALLO ni de los paneles solares
execute in voltaje_espacio:orbita positioned 2 128 8 store result score #q prueba if entity @e[type=item,distance=..40]
execute if score #q prueba matches 2 run say OK sueltan solo los dos módulos
execute unless score #q prueba matches 2 run say FALLO sueltan solo los dos módulos
execute in voltaje_espacio:orbita positioned 2 128 8 as @e[type=item,distance=..40] run data get entity @s Item
execute in voltaje_espacio:orbita run setblock 0 128 13 dispenser[facing=south]
execute in voltaje_espacio:orbita positioned 2 128 8 as @e[type=item,distance=..40,nbt={Item:{id:"voltaje_espacio:modulo_invernadero"}}] run data modify block 0 128 13 Items append from entity @s Item
execute in voltaje_espacio:orbita run data modify block 0 128 13 Items[0].Slot set value 0b
execute in voltaje_espacio:orbita run setblock 0 128 12 air
execute in voltaje_espacio:orbita run setblock 0 128 12 redstone_block
schedule function prueba:orbita_vuelve 5s
