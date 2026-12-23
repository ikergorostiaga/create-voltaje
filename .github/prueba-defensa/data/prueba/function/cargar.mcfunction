# Se carga al arrancar el servidor de prueba. Sin jugadores: los trozos se quedan cargados con forceload.
gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
time set midnight
forceload add -112 -112 111 111
tick rate 60
scoreboard objectives add prueba dummy
schedule function prueba:nuevo 5s
# lo de Voltaje 0.20, en su rincón
forceload add 200 200 239 239
schedule function prueba:veinte 2s
