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
time set 13400
forceload add -48 -48 79 79
fill -13 -61 -14 13 -61 26 polished_deepslate
fill -13 -61 2 13 -61 2 sea_lantern
fill -13 -61 14 13 -61 14 sea_lantern
fill -9 -61 -14 -9 -61 26 sea_lantern
fill 9 -61 -14 9 -61 26 sea_lantern
fill -13 -60 26 13 -48 26 black_concrete
fill -14 -60 -14 -14 -50 26 deepslate_tiles
fill 14 -60 -14 14 -52 26 deepslate_tiles
fill -10 -56 25 -3 -56 25 voltaje:neon_magenta[axis=x,encendido=true]
fill -10 -54 25 -3 -54 25 voltaje:neon_cian[axis=x,encendido=true]
fill 2 -52 25 11 -52 25 voltaje:neon_magenta[axis=x,encendido=true]
fill 2 -57 25 11 -57 25 voltaje:neon_cian[axis=x,encendido=true]
fill -2 -50 25 1 -50 25 voltaje:neon_cian[axis=x,encendido=true]
fill -13 -57 -12 -13 -57 24 voltaje:neon_cian[axis=z,encendido=true]
fill 13 -57 -12 13 -57 24 voltaje:neon_magenta[axis=z,encendido=true]
fill -13 -54 0 -13 -54 12 voltaje:neon_magenta[axis=z,encendido=true]
fill 13 -54 6 13 -54 20 voltaje:neon_cian[axis=z,encendido=true]
schedule function escena:montado 6s
