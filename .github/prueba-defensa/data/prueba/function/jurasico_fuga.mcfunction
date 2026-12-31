execute store result score cr prueba run data get entity @e[tag=j3,limit=1] Saciado
execute if score cr prueba matches 21.. run say OK el triceratops va a comer al comedero
execute unless score cr prueba matches 21.. run say FALLO el triceratops va a comer al comedero
scoreboard players set cr prueba 0
execute if data block 40 -60 0 {RotoE:1b} run scoreboard players set cr prueba 1
execute if data block 40 -60 0 {RotoS:1b} run scoreboard players set cr prueba 1
execute if data block 48 -60 0 {RotoE:1b} run scoreboard players set cr prueba 1
execute if data block 48 -60 0 {RotoS:1b} run scoreboard players set cr prueba 1
execute if data block 40 -60 8 {RotoE:1b} run scoreboard players set cr prueba 1
execute if data block 40 -60 8 {RotoS:1b} run scoreboard players set cr prueba 1
execute if score cr prueba matches 1 run say OK el tiranosaurio hambriento tira una valla sin corriente
execute unless score cr prueba matches 1 run say FALLO el tiranosaurio hambriento tira una valla sin corriente
execute if block 3 -58 24 voltaje_jurasico:hoja_puerta[open=true] run say OK la puerta se abre con redstone
execute unless block 3 -58 24 voltaje_jurasico:hoja_puerta[open=true] run say FALLO la puerta se abre con redstone
setblock 12 -58 0 air destroy
schedule function prueba:jurasico_sitios 3s
