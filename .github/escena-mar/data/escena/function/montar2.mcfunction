# hasta que estén cargadas las cuatro esquinas, no
execute unless loaded -124 -60 -124 run return run schedule function escena:montar2 2s
execute unless loaded 123 -60 -124 run return run schedule function escena:montar2 2s
execute unless loaded -124 -60 123 run return run schedule function escena:montar2 2s
execute unless loaded 123 -60 123 run return run schedule function escena:montar2 2s
fill -120 -61 -120 119 -61 119 sand
fill -124 -60 -124 123 -55 123 sand
fill -120 -60 -120 119 -55 119 air
fill -120 -60 -120 119 -56 119 water
# la isla, con su núcleo, sus muros y unas torretas
fill -15 -60 -11 15 -56 11 sand
fill -11 -60 -15 11 -56 15 sand
fill -13 -55 -9 13 -55 9 sand
fill -9 -55 -13 9 -55 13 sand
fill -10 -55 -8 10 -55 8 grass_block
fill -8 -54 -6 8 -52 6 voltaje_defensa:muro_blindado hollow
fill -7 -54 -5 7 -52 5 air
fill -8 -52 -6 8 -52 6 air
fill -2 -54 -6 2 -53 -6 air
setblock 0 -54 0 voltaje_defensa:nucleo_base
setblock -7 -52 -6 voltaje_defensa:torreta_ametralladora
setblock 7 -52 -6 voltaje_defensa:torreta_ametralladora
setblock 7 -52 6 voltaje_defensa:canon_pesado
schedule function escena:montado 20s
