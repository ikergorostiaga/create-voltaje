execute unless entity @e[tag=b1,nbt={DeathTime:0s}] run say OK y a la segunda cae
execute if entity @e[tag=b1,nbt={DeathTime:0s}] run say FALLO y a la segunda cae
execute if entity @e[type=item,nbt={Item:{id:"voltaje_cromo:katana_neon"}}] run say OK el jefe suelta su katana
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_cromo:katana_neon"}}] run say FALLO el jefe suelta su katana
execute if entity @e[type=item,nbt={Item:{id:"voltaje_cromo:placa_cromo"}}] run say OK y placas de cromo
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_cromo:placa_cromo"}}] run say FALLO y placas de cromo
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
place template voltaje_cromo:clinica -20 -60 4
place template voltaje_cromo:guarida_neon 2 -60 4
place template voltaje_cromo:guarida_oxido 40 -60 4
execute if entity @e[type=voltaje_cromo:cirujano] run say OK en la clínica hay un cirujano
execute unless entity @e[type=voltaje_cromo:cirujano] run say FALLO en la clínica hay un cirujano
execute if entity @e[type=voltaje_cromo:pandillero,nbt={Banda:2}] run say OK y un portero
execute unless entity @e[type=voltaje_cromo:pandillero,nbt={Banda:2}] run say FALLO y un portero
execute store result score cr prueba if entity @e[type=voltaje_cromo:pandillero,nbt={Banda:0}]
execute if score cr prueba matches 8 run say OK ocho Neones en el club
execute unless score cr prueba matches 8 run say FALLO ocho Neones en el club
execute store result score cr prueba if entity @e[type=voltaje_cromo:pandillero,nbt={Banda:1}]
execute if score cr prueba matches 8 run say OK ocho Oxidados en el desguace
execute unless score cr prueba matches 8 run say FALLO ocho Oxidados en el desguace
execute store result score cr prueba if entity @e[type=voltaje_cromo:jefe_banda]
execute if score cr prueba matches 2 run say OK y un jefe en cada sitio
execute unless score cr prueba matches 2 run say FALLO y un jefe en cada sitio
execute store result score cr prueba if entity @e[type=voltaje_cromo:moto_neon]
execute if score cr prueba matches 6 run say OK con sus motos
execute unless score cr prueba matches 6 run say FALLO con sus motos
execute if data block -13 -58 16 Energia run say OK el sillón de la clínica tiene batería
execute unless data block -13 -58 16 Energia run say FALLO el sillón de la clínica tiene batería
schedule function prueba:cromo_calle_fin 3s
