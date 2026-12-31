execute store result score a prueba run voltaje_cromo ciudad estrellas @a[limit=1]
execute if score a prueba matches 1.. run say OK la alarma de la caja avisa a la policía
execute unless score a prueba matches 1.. run say FALLO la alarma de la caja avisa a la policía
execute store result score a prueba run execute at @a[limit=1] if entity @e[type=item,distance=..8]
execute store result score b prueba run clear @a voltaje_cromo:credito 0
scoreboard players operation a prueba += b prueba
execute if score a prueba matches 1.. run say OK la caja se abre y suelta el dinero
execute unless score a prueba matches 1.. run say FALLO la caja se abre y suelta el dinero
voltaje_cromo ciudad estado @a[limit=1]
schedule function escena:e552c 14s
