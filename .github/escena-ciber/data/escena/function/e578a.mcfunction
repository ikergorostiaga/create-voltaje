execute store result score a prueba run voltaje_cromo ciber estado @a[limit=1]
execute if score a prueba matches 1 run say OK se conecta para salir del juego a medias
execute unless score a prueba matches 1 run say FALLO se conecta para salir del juego a medias
tag @a add vuelve
say ESCENA 578
