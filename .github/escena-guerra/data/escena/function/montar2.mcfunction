execute unless loaded -12 -60 -12 run return run schedule function escena:montar2 2s
execute unless loaded 12 -60 12 run return run schedule function escena:montar2 2s
# la base: un patio de ladrillo de piedra con cuatro torres, abierta por los cuatro lados
fill -10 -61 -10 10 -61 10 stone_bricks
fill -4 -61 -4 4 -61 4 voltaje:bloque_acero
fill -10 -60 -10 10 -58 10 voltaje_defensa:muro_blindado hollow
fill -9 -60 -9 9 -58 9 air
fill -10 -58 -10 10 -58 10 air
fill -2 -60 -10 2 -58 10 air
fill -10 -60 -2 10 -58 2 air
fill -10 -60 -10 -8 -57 -8 voltaje_defensa:muro_blindado
fill 8 -60 -10 10 -57 -8 voltaje_defensa:muro_blindado
fill -10 -60 8 -8 -57 10 voltaje_defensa:muro_blindado
fill 8 -60 8 10 -57 10 voltaje_defensa:muro_blindado
setblock 9 -56 -9 voltaje_defensa:canon_pesado
setblock -9 -56 9 voltaje_defensa:canon_pesado
setblock 9 -56 9 voltaje_defensa:torreta_ametralladora
setblock -9 -56 -9 voltaje_defensa:torreta_ametralladora
setblock 0 -60 0 voltaje_defensa:nucleo_guerra
schedule function escena:montado 8s
