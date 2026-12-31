voltaje_cromo ciber estado @a[limit=1]
execute store result score a prueba run execute in minecraft:overworld if entity @a[distance=0..]
execute if score a prueba matches 1 run say OK el círculo lo devuelve a casa
execute unless score a prueba matches 1 run say FALLO el círculo lo devuelve a casa
execute store result score a prueba run clear @a diamond 0
execute if score a prueba matches 10.. run say OK con sus diamantes
execute unless score a prueba matches 10.. run say FALLO con sus diamantes
execute store result score a prueba run clear @a diamond_sword 0
execute if score a prueba matches 1 run say OK y su espada
execute unless score a prueba matches 1 run say FALLO y su espada
execute store result score a prueba run clear @a voltaje_cromo:filo_datos 0
execute if score a prueba matches 0 run say OK y sin los programas
execute unless score a prueba matches 0 run say FALLO y sin los programas
execute store result score a prueba run execute if items entity @a[limit=1] armor.chest iron_chestplate
execute if score a prueba matches 1 run say OK con el peto puesto
execute unless score a prueba matches 1 run say FALLO con el peto puesto
execute store result score a prueba run voltaje_cromo ciber datos @a[limit=1]
execute if score a prueba matches 150.. run say OK se lleva los datos
execute unless score a prueba matches 150.. run say FALLO se lleva los datos
execute store result score a prueba run clear @a voltaje_cromo:credito 0
execute if score a prueba matches 12.. run say OK y el premio
execute unless score a prueba matches 12.. run say FALLO y el premio
execute store result score a prueba run execute in minecraft:overworld if entity @e[type=voltaje_cromo:cuerpo_conectado,distance=0..]
execute if score a prueba matches 0 run say OK el cuerpo ya no está
execute unless score a prueba matches 0 run say FALLO el cuerpo ya no está
schedule function escena:e577 2s
