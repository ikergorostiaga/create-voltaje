gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule sendCommandFeedback false
gamerule announceAdvancements false
gamerule doMobLoot false
time set 5000
weather clear
forceload add -48 -48 47 47
execute unless entity @e[tag=ancla] run schedule function escena:montar 15s
