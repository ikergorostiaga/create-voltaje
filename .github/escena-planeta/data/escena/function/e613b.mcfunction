execute if entity @a[advancements={voltaje_planeta:sonda=true}] run say OK la sonda manda los datos a quien la puso
execute unless entity @a[advancements={voltaje_planeta:sonda=true}] run say FALLO la sonda manda los datos a quien la puso
execute store result score a prueba run clear @a voltaje_planeta:datos_tormenta 0
execute if score a prueba matches 4.. run say OK y son cuatro de un EF3
execute unless score a prueba matches 4.. run say FALLO y son cuatro de un EF3
