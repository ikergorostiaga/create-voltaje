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
forceload add -96 -32 95 111
forceload add 96 -32 175 79
schedule function escena:montar2 14s
schedule function escena:montado 26s
