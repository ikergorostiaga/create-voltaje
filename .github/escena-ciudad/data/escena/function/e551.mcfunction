voltaje_cromo ciudad estado @a[limit=1]
voltaje_cromo ciudad cuenta @a[limit=1]
execute store result score a prueba run execute at @a[limit=1] if entity @e[type=voltaje_cromo:ciudadano,distance=..90]
execute if score a prueba matches 10.. run say OK la calle se llena de gente
execute unless score a prueba matches 10.. run say FALLO la calle se llena de gente
execute store result score a prueba run execute at @a[limit=1] if entity @e[type=voltaje_cromo:aerocoche,distance=..120]
execute if score a prueba matches 5.. run say OK y de coches
execute unless score a prueba matches 5.. run say FALLO y de coches
voltaje_cromo ciudad taxi @a[limit=1] 1
schedule function escena:e551b 14s
