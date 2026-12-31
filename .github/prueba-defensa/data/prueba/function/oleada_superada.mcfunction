execute if data block 0 -60 0 {Oleada:2,EnCurso:0b} run say OK oleada 1 superada
execute unless data block 0 -60 0 {Oleada:2,EnCurso:0b} run say FALLO oleada 1 superada
execute if entity @e[type=item,nbt={Item:{id:"voltaje_defensa:chatarra_asedio"}}] run say OK botín de la oleada
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_defensa:chatarra_asedio"}}] run say FALLO botín de la oleada

# --- asedio sin torretas: oleada 5 (con Coloso) contra un recinto cerrado
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -4 -60 -4 4 -60 4 air replace voltaje_defensa:torreta_ametralladora
setblock 0 -60 1 air
fill -3 -60 -3 3 -58 -3 voltaje_defensa:muro_blindado
fill -3 -60 3 3 -58 3 voltaje_defensa:muro_blindado
fill -3 -60 -3 -3 -58 3 voltaje_defensa:muro_blindado
fill 3 -60 -3 3 -58 3 voltaje_defensa:muro_blindado
data merge block 0 -60 0 {Oleada:5,Vida:200,Energy:0}
schedule function prueba:asedio 2s
