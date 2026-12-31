execute store result score a prueba run execute at @a[limit=1] if entity @e[type=voltaje_cromo:agente,distance=..60]
execute if score a prueba matches 5.. run say OK llegan más policías
execute unless score a prueba matches 5.. run say FALLO llegan más policías
voltaje_cromo ciudad cuenta @a[limit=1]
voltaje_cromo ciudad estrellas @a[limit=1] 0
schedule function escena:e553 1s
