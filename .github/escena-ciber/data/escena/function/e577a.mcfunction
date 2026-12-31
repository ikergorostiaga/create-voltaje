say ESCENA 577
execute store result score a prueba run voltaje_cromo ciber estado @a[limit=1]
execute if score a prueba matches 1 run say OK se conecta otra vez, tirado en el suelo
execute unless score a prueba matches 1 run say FALLO se conecta otra vez, tirado en el suelo
voltaje_cromo ciber golpear @a[limit=1]
schedule function escena:e577b 2s
