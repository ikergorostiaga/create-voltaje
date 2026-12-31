scoreboard players set cr prueba 0
execute store result score cr prueba if entity @e[tag=e3z,nbt={Health:20.0f}]
execute if score cr prueba matches ..2 run say OK los zombis hackeados se pelean entre ellos
execute unless score cr prueba matches ..2 run say FALLO los zombis hackeados se pelean entre ellos
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -20 -60 -8 80 -56 40 air
schedule function prueba:cromo_calle 2s
