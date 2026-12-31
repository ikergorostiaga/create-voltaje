voltaje_cromo ciber limpiar @a[limit=1]
voltaje_cromo ciber estado @a[limit=1]
execute store result score a prueba run voltaje_cromo ciber hecha @a[limit=1]
execute if score a prueba matches 1 run say OK al acabar con todos la sala queda limpia
execute unless score a prueba matches 1 run say FALLO al acabar con todos la sala queda limpia
voltaje_cromo ciber sala @a[limit=1] DATOS
schedule function escena:e575 3s
