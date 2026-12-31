say ESCENA 576
voltaje_cromo ciber estado @a[limit=1]
execute store result score a prueba run execute in voltaje_cromo:ciberespacio if entity @e[type=voltaje_cromo:ancla,distance=0..]
execute if score a prueba matches 4 run say OK el Daemon levanta sus cuatro anclas
execute unless score a prueba matches 4 run say FALLO el Daemon levanta sus cuatro anclas
schedule function escena:e576a 12s
