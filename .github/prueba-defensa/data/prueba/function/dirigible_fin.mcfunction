execute unless entity @e[type=voltaje_defensa:dirigible] run say OK las antiaéreas derriban el Dirigible
execute if entity @e[type=voltaje_defensa:dirigible] run say FALLO las antiaéreas derriban el Dirigible
execute as @e[type=voltaje_defensa:dirigible] run data get entity @s Health
execute if entity @e[type=item,nbt={Item:{id:"voltaje_defensa:obus"}}] run say OK botín del Dirigible
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_defensa:obus"}}] run say FALLO botín del Dirigible
execute as @e[type=!item,type=!experience_orb] run say sigue aquí
schedule function prueba:nuclear 1s
