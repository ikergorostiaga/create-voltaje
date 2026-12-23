execute if data block 0 -60 0 {EnCurso:1b} run say OK la oleada empieza con redstone
execute unless data block 0 -60 0 {EnCurso:1b} run say FALLO la oleada empieza con redstone
execute if entity @e[type=zombie] run say OK llegan enemigos
execute unless entity @e[type=zombie] run say FALLO llegan enemigos
schedule function prueba:oleada_superada 60s
