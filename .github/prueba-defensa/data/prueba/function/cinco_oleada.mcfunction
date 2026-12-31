execute if entity @e[type=voltaje_defensa:titan] run say OK en la oleada 30 viene el Titán
execute unless entity @e[type=voltaje_defensa:titan] run say FALLO en la oleada 30 viene el Titán
setblock 0 -60 1 air
setblock 0 -60 0 air
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
schedule function prueba:seis 2s
