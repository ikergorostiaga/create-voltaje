execute store result score a prueba run voltaje_cromo ciudad estado @a[limit=1]
execute if score a prueba matches 0 run say OK el coche llega al garaje
execute unless score a prueba matches 0 run say FALLO el coche llega al garaje
voltaje_cromo ciudad estrellas @a[limit=1] 0
voltaje_cromo ciudad encargo @a[limit=1] escolta 0
schedule function escena:e556 1s
