execute if data storage escena:estado montado run return 0
data modify storage escena:estado montado set value 1b
gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule sendCommandFeedback false
gamerule announceAdvancements false
gamerule keepInventory true
difficulty peaceful
time set 4000
weather clear
forceload add -64 -64 95 47
forceload add -64 48 95 175
schedule function escena:montar2 14s
schedule function escena:montado 34s
