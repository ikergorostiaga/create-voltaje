execute if data storage escena:estado montado run return 0
data modify storage escena:estado montado set value 1b
gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule sendCommandFeedback false
gamerule announceAdvancements false
gamerule keepInventory true
difficulty normal
time set 4000
weather clear
forceload add -48 -48 111 111
schedule function escena:montar2 8s
schedule function escena:montado 14s
