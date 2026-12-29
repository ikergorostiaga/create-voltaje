# al abrir el mundo para las fotos se vuelve a cargar todo: que no lo monte otra vez encima
execute if data storage escena:estado montado run return 0
data modify storage escena:estado montado set value 1b
gamerule commandModificationBlockLimit 4000000
gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule sendCommandFeedback false
gamerule announceAdvancements false
forceload add -112 -112 111 -1
forceload add -112 0 111 111
schedule function escena:montar2 4s
