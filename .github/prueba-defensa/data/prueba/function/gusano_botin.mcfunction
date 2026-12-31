execute if entity @e[type=item,nbt={Item:{id:"voltaje_defensa:mejora_dano"}}] run say OK botín del Gusano
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_defensa:mejora_dano"}}] run say FALLO botín del Gusano
setblock -40 -60 0 air
setblock -40 -60 1 air
fill -60 -63 -20 -20 -61 20 dirt replace air
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
schedule function prueba:montar 1s
