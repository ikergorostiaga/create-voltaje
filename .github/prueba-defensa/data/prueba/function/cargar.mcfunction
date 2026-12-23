# Se carga al arrancar el servidor de prueba. Sin jugadores: los trozos se quedan cargados con forceload.
gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
time set midnight
forceload add -112 -112 111 111
tick rate 60
scoreboard objectives add prueba dummy
schedule function prueba:montar 5s
