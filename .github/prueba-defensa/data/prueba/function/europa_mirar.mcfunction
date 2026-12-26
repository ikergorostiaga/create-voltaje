execute if entity @e[tag=emed] run say OK las medusas viven en el agua
execute unless entity @e[tag=emed] run say FALLO las medusas viven en el agua
execute if entity @e[tag=erape,nbt={Health:34.0f}] run say OK y los rapes
execute unless entity @e[tag=erape,nbt={Health:34.0f}] run say FALLO y los rapes
execute if entity @e[tag=epas,nbt={Health:20.0f}] run say OK en el batiscafo se respira
execute unless entity @e[tag=epas,nbt={Health:20.0f}] run say FALLO en el batiscafo se respira
execute if entity @e[tag=ebat,nbt={Casco:80}] run say OK y no se rompe solo
execute unless entity @e[tag=ebat,nbt={Casco:80}] run say FALLO y no se rompe solo
execute store result score #q prueba run data get entity @e[tag=ebat,limit=1] Aire
execute if score #q prueba matches 310.. run say OK con batería, el batiscafo saca aire del agua
execute unless score #q prueba matches 310.. run say FALLO con batería, el batiscafo saca aire del agua
execute store result score #q prueba run data get entity @e[tag=ebat2,limit=1] Aire
execute if score #q prueba matches 260..299 run say OK sin batería, el batiscafo gasta su aire
execute unless score #q prueba matches 260..299 run say FALLO sin batería, el batiscafo gasta su aire
execute if entity @e[tag=ediana,nbt={Health:10.0f}] run say FALLO el arpón da en el blanco
execute unless entity @e[tag=ediana,nbt={Health:10.0f}] run say OK el arpón da en el blanco
execute store result score #q prueba run execute in voltaje_espacio:europa run data get block 26 252 8 Energia
execute if score #q prueba matches 100000.. run say OK el generador hidrotermal da energía
execute unless score #q prueba matches 100000.. run say FALLO el generador hidrotermal da energía
execute in voltaje_espacio:europa if block 26 252 8 voltaje_espacio:generador_hidrotermal[activa=true] run say OK y se enciende
execute in voltaje_espacio:europa unless block 26 252 8 voltaje_espacio:generador_hidrotermal[activa=true] run say FALLO y se enciende
execute in voltaje_espacio:europa if data block -47 209 18 {Cerrada:1b} run say OK la base de Europa se puede cerrar
execute in voltaje_espacio:europa unless data block -47 209 18 {Cerrada:1b} run say FALLO la base de Europa se puede cerrar
execute in voltaje_espacio:europa run data get block -47 209 18
execute store result score #q prueba run execute in voltaje_espacio:europa run data get block -47 209 18 Volumen
execute if score #q prueba matches 400.. run say OK y es grande
execute unless score #q prueba matches 400.. run say FALLO y es grande
