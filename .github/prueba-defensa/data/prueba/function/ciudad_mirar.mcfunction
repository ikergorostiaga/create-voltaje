execute store result score cr prueba run voltaje_cromo ciudad mirar
execute if score cr prueba matches 0 run say OK los edificios de la ciudad, sus tiendas y sus dueños
execute unless score cr prueba matches 0 run say FALLO los edificios de la ciudad, sus tiendas y sus dueños
execute in voltaje_cromo:ciudad as @e[type=item,distance=0..] run say se ha caido en la ciudad
execute in voltaje_cromo:ciudad unless entity @e[type=item,distance=0..] run say OK no se cae nada en la ciudad
execute in voltaje_cromo:ciudad if entity @e[type=item,distance=0..] run say FALLO no se cae nada en la ciudad: @e[type=item,distance=0..]
execute store result score cr prueba run voltaje_cromo ciudad probar
execute if score cr prueba matches 0 run say OK el cajero, el taxi, los encargos, la policía, las bandas, las tiendas y los aerocoches
execute unless score cr prueba matches 0 run say FALLO el cajero, el taxi, los encargos, la policía, las bandas, las tiendas y los aerocoches
schedule function prueba:ciudad_fin 5s
