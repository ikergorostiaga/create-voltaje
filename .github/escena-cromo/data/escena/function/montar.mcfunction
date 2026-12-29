execute if data storage escena:estado montado run return 0
data modify storage escena:estado montado set value 1b
gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule sendCommandFeedback false
gamerule announceAdvancements false
gamerule fallDamage true
time set 4000
forceload add -48 -48 79 79
fill -7 -61 -6 7 -61 8 polished_deepslate
fill -7 -60 -6 7 -55 -6 black_concrete
fill -7 -60 -6 -7 -55 3 black_concrete
fill 7 -60 -6 7 -55 3 black_concrete
fill -6 -57 -5 6 -57 -5 voltaje:neon_magenta[axis=x,encendido=true]
fill -6 -59 -5 6 -59 -5 voltaje:neon_cian[axis=x,encendido=true]
fill -6 -55 -5 6 -55 -5 voltaje:neon_cian[axis=x,encendido=true]
fill -6 -57 -4 -6 -57 2 voltaje:neon_magenta[axis=z,encendido=true]
fill 6 -57 -4 6 -57 2 voltaje:neon_cian[axis=z,encendido=true]
setblock 0 -60 0 voltaje_cromo:sillon_operaciones[facing=north,parte=pies]
setblock 0 -60 -1 voltaje_cromo:sillon_operaciones[facing=north,parte=cabecera]
data merge block 0 -60 0 {Energia:400000}
setblock 4 -60 -4 voltaje_cromo:bloque_cromo
setblock 4 -59 -4 voltaje_cromo:bloque_cromo
setblock 5 -60 -4 voltaje_cromo:bloque_cromo
setblock -5 -60 -4 smithing_table
fill 30 -60 0 42 -55 0 deepslate_bricks
fill 30 -60 8 42 -55 8 deepslate_bricks
fill 30 -60 0 30 -55 8 deepslate_bricks
fill 42 -60 0 42 -55 8 deepslate_bricks
fill 30 -55 0 42 -55 8 deepslate_bricks
setblock 33 -60 6 chest
setblock 39 -60 5 barrel
fill 10 -60 40 40 -52 40 cyan_terracotta
fill 10 -57 40 40 -57 40 black_concrete
schedule function escena:montado 6s
