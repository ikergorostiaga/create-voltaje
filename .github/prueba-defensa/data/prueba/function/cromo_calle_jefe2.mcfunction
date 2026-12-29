execute if entity @e[tag=b1,nbt={DeathTime:0s}] run say OK el jefe revive con su segundo corazón
execute unless entity @e[tag=b1,nbt={DeathTime:0s}] run say FALLO el jefe revive con su segundo corazón
damage @e[tag=b1,limit=1] 5000 minecraft:generic
damage @e[tag=b2,limit=1] 5000 minecraft:generic
schedule function prueba:cromo_calle_sitios 2s
