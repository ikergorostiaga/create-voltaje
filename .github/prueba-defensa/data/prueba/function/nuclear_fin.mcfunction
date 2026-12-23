execute unless entity @e[tag=nuclear] run say OK la nuclear arrasa
execute if entity @e[tag=nuclear] run say FALLO la nuclear arrasa
execute if block 0 -61 10 voltaje_defensa:muro_blindado run say OK el muro blindado aguanta la nuclear
execute unless block 0 -61 10 voltaje_defensa:muro_blindado run say FALLO el muro blindado aguanta la nuclear
say PRUEBA TERMINADA
