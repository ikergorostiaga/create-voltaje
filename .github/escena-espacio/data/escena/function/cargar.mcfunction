gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule sendCommandFeedback false
gamerule announceAdvancements false
time set 3500
forceload add -48 -48 63 47
execute in voltaje_espacio:luna run forceload add -80 -80 95 95
execute in voltaje_espacio:marte run forceload add -80 -80 95 95
execute in voltaje_espacio:orbita run forceload add -48 -48 47 47
schedule function escena:montar 16s
