voltaje_cromo ciber estado @a[limit=1]
execute store result score a prueba run execute in voltaje_cromo:ciberespacio if entity @e[type=voltaje_cromo:daemon,distance=0..]
execute if score a prueba matches 0 run say OK el Daemon cae
execute unless score a prueba matches 0 run say FALLO el Daemon cae
voltaje_cromo ciber salida @a[limit=1]
schedule function escena:e576d 7s
