execute positioned -100 -61 -100 if entity @e[type=voltaje_defensa:comandante,distance=..60] run say OK la base trae a su Comandante
execute positioned -100 -61 -100 unless entity @e[type=voltaje_defensa:comandante,distance=..60] run say FALLO la base trae a su Comandante
execute if block 72 -60 -87 voltaje_defensa:nucleo_enemigo run say OK la base tiene su núcleo
execute unless block 72 -60 -87 voltaje_defensa:nucleo_enemigo run say FALLO la base tiene su núcleo
execute positioned -50 -27 95 if entity @e[tag=para,distance=..8,nbt={Paracaidas:1b}] run say OK el paracaidista baja despacio
execute positioned -50 -27 95 unless entity @e[tag=para,distance=..8,nbt={Paracaidas:1b}] run say FALLO el paracaidista baja despacio
data get entity @e[tag=para,limit=1] Pos
damage @e[tag=comandante,limit=1] 95 generic
