execute if data entity @e[tag=cargos,limit=1] {Abierto:1b} run say OK la válvula de refrigerante tumba a Argos
execute unless data entity @e[tag=cargos,limit=1] {Abierto:1b} run say FALLO la válvula de refrigerante tumba a Argos
execute if block 763 -56 793 voltaje:valvula_refrigerante[enabled=false] run say OK y la válvula se queda sin presión
execute unless block 763 -56 793 voltaje:valvula_refrigerante[enabled=false] run say FALLO y la válvula se queda sin presión
kill @e[tag=cargos]
schedule function prueba:central_fin 9s
