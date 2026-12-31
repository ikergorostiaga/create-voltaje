tag @a remove vuelve
voltaje_cromo ciber estado @a[limit=1]
execute store result score a prueba run execute in minecraft:overworld if entity @a[distance=0..]
execute if score a prueba matches 1 run say OK al volver a entrar en el mundo está en su cuerpo
execute unless score a prueba matches 1 run say FALLO al volver a entrar en el mundo está en su cuerpo
execute store result score a prueba run clear @a diamond 0
execute if score a prueba matches 10.. run say OK y no ha perdido nada
execute unless score a prueba matches 10.. run say FALLO y no ha perdido nada
execute store result score a prueba run voltaje_cromo ciber estado @a[limit=1]
execute if score a prueba matches 0 run say OK y ya no está conectado
execute unless score a prueba matches 0 run say FALLO y ya no está conectado
say VUELTA HECHA
