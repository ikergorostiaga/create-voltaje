$execute positioned $(x) $(y) $(z) if block ~ ~ ~ voltaje_defensa:nucleo_guerra if data block ~ ~ ~ {Maquina:1b,Fase:2} run say OK el fuerte se despliega con su núcleo
$execute positioned $(x) $(y) $(z) unless data block ~ ~ ~ {Maquina:1b,Fase:2} run say FALLO el fuerte se despliega con su núcleo
$execute positioned $(x) $(y) $(z) if block ~-8 ~6 ~-8 voltaje_defensa:torreta_enemiga if block ~ ~4 ~-10 voltaje_defensa:torreta_enemiga unless block ~10 ~4 ~ voltaje_defensa:torreta_enemiga run say OK el fuerte lleva las torretas de su nivel
$execute positioned $(x) $(y) $(z) unless block ~-8 ~6 ~-8 voltaje_defensa:torreta_enemiga run say FALLO el fuerte lleva las torretas de su nivel
$execute positioned $(x) $(y) $(z) if entity @e[type=voltaje_defensa:comandante,distance=..12] if entity @e[type=voltaje_defensa:soldado_asalto,distance=..12] run say OK el fuerte tiene su guarnición
$execute positioned $(x) $(y) $(z) unless entity @e[type=voltaje_defensa:comandante,distance=..12] run say FALLO el fuerte tiene su guarnición
