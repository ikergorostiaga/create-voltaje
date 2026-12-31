execute if data block 8 -60 0 {RotoE:1b} run say OK si falta un cable, el tramo se cae
execute unless data block 8 -60 0 {RotoE:1b} run say FALLO si falta un cable, el tramo se cae
execute store result score cr prueba run voltaje_jurasico arreglar 8 -60 0
execute if score cr prueba matches 2 run say OK y se arregla con dos cadenas
execute unless score cr prueba matches 2 run say FALLO y se arregla con dos cadenas
execute if block 12 -58 0 voltaje_jurasico:cable_valla run say OK los cables vuelven a su sitio
execute unless block 12 -58 0 voltaje_jurasico:cable_valla run say FALLO los cables vuelven a su sitio
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -20 -60 -8 70 -57 44 air
fill -20 -56 -8 70 -53 44 air
fill -20 -52 -8 70 -49 44 air
fill -20 -48 -8 70 -45 44 air
fill -20 -44 -8 70 -41 44 air
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
place template voltaje_jurasico:parque_abandonado -20 -62 0
place template voltaje_jurasico:yacimiento 40 -64 0
execute if entity @e[type=voltaje_jurasico:trex] run say OK en el parque abandonado hay un tiranosaurio
execute unless entity @e[type=voltaje_jurasico:trex] run say FALLO en el parque abandonado hay un tiranosaurio
execute store result score cr prueba if entity @e[type=voltaje_jurasico:raptor]
execute if score cr prueba matches 2 run say OK y dos raptores
execute unless score cr prueba matches 2 run say FALLO y dos raptores
schedule function prueba:jurasico_fin 4s
