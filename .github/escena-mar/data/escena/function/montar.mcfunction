# al abrir el mundo para las fotos se vuelve a cargar todo: que no lo monte otra vez encima
execute if data storage escena:estado montado run return 0
data modify storage escena:estado montado set value 1b
gamerule commandModificationBlockLimit 4000000
gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule sendCommandFeedback false
gamerule announceAdvancements false
# un mar de 240 por 240 y cinco de hondo, con fondo de arena y playa alrededor
forceload add -128 -128 127 -1
forceload add -128 0 127 127
schedule function escena:montar2 4s
