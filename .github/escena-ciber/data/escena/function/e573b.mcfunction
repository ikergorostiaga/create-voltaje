voltaje_cromo ciber estado @a[limit=1]
execute store result score a prueba run execute in voltaje_cromo:ciberespacio if entity @a[distance=0..]
execute if score a prueba matches 1 run say OK entra en la red
execute unless score a prueba matches 1 run say FALLO entra en la red
execute store result score a prueba run clear @a diamond 0
execute if score a prueba matches 0 run say OK y deja fuera sus cosas
execute unless score a prueba matches 0 run say FALLO y deja fuera sus cosas
execute store result score a prueba run clear @a voltaje_cromo:filo_datos 0
execute if score a prueba matches 1 run say OK lleva los programas
execute unless score a prueba matches 1 run say FALLO lleva los programas
execute store result score a prueba run execute in minecraft:overworld positioned 2.5 -60 2.5 if entity @e[type=voltaje_cromo:cuerpo_conectado,distance=..3]
execute if score a prueba matches 1 run say OK su cuerpo se queda en el sillón
execute unless score a prueba matches 1 run say FALLO su cuerpo se queda en el sillón
execute store result score a prueba run execute in minecraft:overworld run data get block 2 -60 2 Energia
execute if score a prueba matches 800000..862000 run say OK y el sillón gasta energía
execute unless score a prueba matches 800000..862000 run say FALLO y el sillón gasta energía
effect give @a resistance infinite 4 true
schedule function escena:e574 2s
