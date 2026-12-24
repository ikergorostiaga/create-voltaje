gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule sendCommandFeedback false
gamerule announceAdvancements false
time set 5000
forceload add -48 -48 95 95
forceload add -48 -112 95 -49
forceload add -48 -192 95 -113
forceload add -48 -272 95 -208
forceload add -48 -400 95 -273
forceload add 96 -352 207 -241
kill @e[type=!player]
schedule function escena:montar 2s
