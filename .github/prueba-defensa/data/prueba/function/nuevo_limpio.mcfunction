execute unless block 60 -60 -100 voltaje_defensa:campo_energia run say OK el campo se apaga sin poste
execute if block 60 -60 -100 voltaje_defensa:campo_energia run say FALLO el campo se apaga sin poste
execute unless entity @e[type=voltaje_defensa:dron_centinela] run say OK sin hangar no hay dron
execute if entity @e[type=voltaje_defensa:dron_centinela] run say FALLO sin hangar no hay dron
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
schedule function prueba:tres 1s
