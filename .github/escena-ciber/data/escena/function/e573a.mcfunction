say ESCENA 573
execute store result score a prueba run execute in minecraft:overworld run voltaje_cromo ciber sillon @a[limit=1] 2 -60 2 0
execute if score a prueba matches 1 run say OK el sillón lo duerme
execute unless score a prueba matches 1 run say FALLO el sillón lo duerme
schedule function escena:e573b 5s
