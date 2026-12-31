execute store result score a prueba run voltaje_cromo ciudad estado @a[limit=1]
execute if score a prueba matches 0 run say OK al echarlos a todos se acaba el encargo
execute unless score a prueba matches 0 run say FALLO al echarlos a todos se acaba el encargo
voltaje_cromo ciudad encargo @a[limit=1] coche 1
schedule function escena:e555 1s
