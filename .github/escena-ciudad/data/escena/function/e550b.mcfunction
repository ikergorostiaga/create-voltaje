execute store result score a prueba run execute if entity @e[type=voltaje_cromo:aerocoche]
execute if score a prueba matches 1.. run say OK el taxi baja a por él
execute unless score a prueba matches 1.. run say FALLO el taxi baja a por él
ride @a[limit=1] mount @e[type=voltaje_cromo:aerocoche,limit=1]
schedule function escena:e550c 14s
