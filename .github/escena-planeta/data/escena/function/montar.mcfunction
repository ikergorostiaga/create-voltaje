execute if data storage escena:estado montado run return 0
data modify storage escena:estado montado set value 1b
gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule sendCommandFeedback false
gamerule announceAdvancements false
gamerule doMobLoot false
gamerule keepInventory true
difficulty normal
time set 6000
fill -6 -61 -4 8 -61 6 voltaje_planeta:hormigon_armado
setblock -4 -60 0 voltaje_planeta:estacion_alertas[facing=south]{Energia:100000}
setblock -1 -60 0 voltaje_planeta:sismografo[facing=south]{Energia:50000}
setblock 2 -60 0 voltaje_planeta:estabilizador[facing=south]{Energia:400000,Radio:8,Visible:0b}
setblock 5 -60 0 voltaje_planeta:generador_desastres[facing=south]{Energia:6000000}
setblock 7 -60 2 voltaje_planeta:caja_naufragio
setblock -6 -60 2 voltaje_planeta:cumulo_sismico[facing=up]
setblock 7 -60 4 voltaje_planeta:escaleras_hormigon_armado[facing=south]
setblock 6 -60 4 voltaje_planeta:losa_hormigon_armado
forceload add 128 128 303 303
forceload add 400 0 495 95
forceload add 400 160 559 303
schedule function escena:montar2 8s
schedule function escena:montado 30s
scoreboard objectives add prueba dummy
