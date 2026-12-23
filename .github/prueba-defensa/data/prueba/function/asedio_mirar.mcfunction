execute if entity @e[type=voltaje_defensa:coloso_asedio] run say OK el Coloso viene en la oleada 5
execute unless entity @e[type=voltaje_defensa:coloso_asedio] run say FALLO el Coloso viene en la oleada 5
schedule function prueba:asedio_fin 100s
