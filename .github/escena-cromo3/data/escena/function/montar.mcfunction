execute if data storage escena:estado montado run return 0
data modify storage escena:estado montado set value 1b
gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule sendCommandFeedback false
gamerule announceAdvancements false
gamerule doMobLoot false
gamerule mobGriefing false
difficulty normal
time set 14200
forceload add -48 -48 79 79
fill -13 -61 -14 13 -61 26 polished_deepslate
fill -13 -61 2 13 -61 2 sea_lantern
fill -13 -61 14 13 -61 14 sea_lantern
fill -9 -61 -14 -9 -61 26 sea_lantern
fill 9 -61 -14 9 -61 26 sea_lantern
fill -13 -60 26 13 -48 26 black_concrete
fill -14 -60 -14 -14 -50 26 deepslate_tiles
fill 14 -60 -14 14 -52 26 deepslate_tiles
fill -10 -56 25 -3 -56 25 voltaje:neon_magenta[axis=x,encendido=true]{Pinchado:1b}
fill -10 -54 25 -3 -54 25 voltaje:neon_cian[axis=x,encendido=true]{Pinchado:1b}
fill 2 -52 25 11 -52 25 voltaje:neon_magenta[axis=x,encendido=true]{Pinchado:1b}
fill 2 -57 25 11 -57 25 voltaje:neon_cian[axis=x,encendido=true]{Pinchado:1b}
fill -2 -50 25 1 -50 25 voltaje:neon_cian[axis=x,encendido=true]{Pinchado:1b}
fill -13 -57 -12 -13 -57 24 voltaje:neon_cian[axis=z,encendido=true]{Pinchado:1b}
fill 13 -57 -12 13 -57 24 voltaje:neon_magenta[axis=z,encendido=true]{Pinchado:1b}
fill -13 -54 0 -13 -54 12 voltaje:neon_magenta[axis=z,encendido=true]{Pinchado:1b}
fill 13 -54 6 13 -54 20 voltaje:neon_cian[axis=z,encendido=true]{Pinchado:1b}
team add paz
fill -48 -61 -37 79 -61 -23 black_concrete
fill -46 -61 -30 -42 -61 -30 sea_lantern
fill -34 -61 -30 -30 -61 -30 sea_lantern
fill -22 -61 -30 -18 -61 -30 sea_lantern
fill -10 -61 -30 -6 -61 -30 sea_lantern
fill 2 -61 -30 6 -61 -30 sea_lantern
fill 14 -61 -30 18 -61 -30 sea_lantern
fill 26 -61 -30 30 -61 -30 sea_lantern
fill 38 -61 -30 42 -61 -30 sea_lantern
fill 50 -61 -30 54 -61 -30 sea_lantern
fill 62 -61 -30 66 -61 -30 sea_lantern
fill 74 -61 -30 78 -61 -30 sea_lantern
fill -48 -60 -46 79 -50 -46 black_concrete
fill -46 -57 -45 -32 -57 -45 voltaje:neon_magenta[axis=x,encendido=true]{Pinchado:1b}
fill -28 -54 -45 -14 -54 -45 voltaje:neon_cian[axis=x,encendido=true]{Pinchado:1b}
fill -10 -57 -45 4 -57 -45 voltaje:neon_cian[axis=x,encendido=true]{Pinchado:1b}
fill 8 -53 -45 22 -53 -45 voltaje:neon_magenta[axis=x,encendido=true]{Pinchado:1b}
fill 26 -56 -45 40 -56 -45 voltaje:neon_cian[axis=x,encendido=true]{Pinchado:1b}
fill 44 -54 -45 58 -54 -45 voltaje:neon_magenta[axis=x,encendido=true]{Pinchado:1b}
fill 62 -57 -45 76 -57 -45 voltaje:neon_cian[axis=x,encendido=true]{Pinchado:1b}
fill -48 -61 28 79 -61 79 gray_concrete
fill -48 -60 30 -20 -53 70 deepslate_tiles
fill -48 -52 50 -20 -52 70 gray_concrete
schedule function escena:montado 6s
