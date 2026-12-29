execute store result score cr prueba run data get block 34 -60 8 Energia
execute if score cr prueba matches 10000.. run say OK al sillón le entra energía por la cabecera
execute unless score cr prueba matches 10000.. run say FALLO al sillón le entra energía por la cabecera
execute if entity @e[tag=c8b,nbt={Health:20.0f}] run say OK el gólem no ve al que está camuflado
execute unless entity @e[tag=c8b,nbt={Health:20.0f}] run say FALLO el gólem no ve al que está camuflado
execute if entity @e[tag=c6,nbt={Health:20.0f}] run say OK con las piernas de titanio, caer desde 20 bloques no hace daño
execute unless entity @e[tag=c6,nbt={Health:20.0f}] run say FALLO con las piernas de titanio, caer desde 20 bloques no hace daño
execute unless entity @e[tag=c7,nbt={Health:20.0f}] run say OK y sin ellas, sí
execute if entity @e[tag=c7,nbt={Health:20.0f}] run say FALLO y sin ellas, sí
data merge block 34 -60 8 {Energia:200000}
execute store result score cr prueba run voltaje_cromo tumbar 34 -60 8 @e[tag=c10,limit=1]
execute if score cr prueba matches 1 run say OK el voluntario se tumba en el sillón
execute unless score cr prueba matches 1 run say FALLO el voluntario se tumba en el sillón
execute store result score cr prueba run voltaje_cromo operar 34 -60 8 @e[tag=c10,limit=1] nanobots raro
execute if score cr prueba matches 1 run say OK empieza la operación
execute unless score cr prueba matches 1 run say FALLO empieza la operación
effect give @e[tag=c11,limit=1] minecraft:blindness 30
schedule function prueba:cromo_mirar 7s
