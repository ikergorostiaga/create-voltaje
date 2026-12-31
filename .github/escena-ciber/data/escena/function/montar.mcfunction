# al volver a abrir el mundo a mitad de una conexión
schedule function escena:vuelta_si 8s
execute if data storage escena:estado montado run return 0
data modify storage escena:estado montado set value 1b
gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule sendCommandFeedback false
gamerule announceAdvancements false
gamerule keepInventory true
difficulty normal
time set 6000
scoreboard objectives add prueba dummy
schedule function escena:montado 3s
