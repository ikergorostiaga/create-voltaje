voltaje_cromo ciber limpiar @a[limit=1]
voltaje_cromo ciber estado @a[limit=1]
execute store result score a prueba run voltaje_cromo ciber hecha @a[limit=1]
execute if score a prueba matches 1 run say OK con los nodos abiertos cae el muro
execute unless score a prueba matches 1 run say FALLO con los nodos abiertos cae el muro
voltaje_cromo ciber sala @a[limit=1] NUCLEO 0 1 -13 0 4
schedule function escena:e576 5s
