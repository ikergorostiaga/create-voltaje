gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule sendCommandFeedback false
gamerule announceAdvancements false
time set 5000
forceload add -48 -48 95 95
forceload add -48 -112 95 -49
forceload add -48 -192 95 -113
kill @e[type=!player]
schedule function escena:montar 2s
