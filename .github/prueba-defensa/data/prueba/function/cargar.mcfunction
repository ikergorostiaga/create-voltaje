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
# lo de Voltaje: Espacio: la Luna, y en la Tierra la plataforma del cohete
forceload add 240 240 271 271
execute in voltaje_espacio:luna run forceload add -64 -64 63 63
execute in voltaje_espacio:luna run forceload add 240 240 271 271
schedule function prueba:luna 6s
# Marte, y la plataforma del cohete de carga
forceload add 300 300 331 331
execute in voltaje_espacio:marte run forceload add -64 -64 63 63
schedule function prueba:marte 6s
# la estación, y la plataforma del cohete que va a ella
forceload add 340 340 371 371
execute in voltaje_espacio:orbita run forceload add -48 -48 47 47
schedule function prueba:orbita 8s
# lo de Voltaje 0.21: la recreativa y la avioneta, que necesita sitio para volar
forceload add 400 400 447 639
schedule function prueba:veintiuno 4s
# lo de Voltaje 0.22: la campaña y los drones constructores
forceload add 480 480 527 527
schedule function prueba:veintidos 5s
# Europa
execute in voltaje_espacio:europa run forceload add -64 -64 63 63
scoreboard players set #salto prueba 0
schedule function prueba:europa 9s
# el cinturón de asteroides
execute in voltaje_espacio:asteroides run forceload add -64 -64 63 63
schedule function prueba:asteroides 10s
# el portal estelar: uno en la Tierra y otro en la Luna
forceload add 540 540 571 571
schedule function prueba:portal 12s
# lo de Voltaje 0.23: el laboratorio genético
forceload add 700 700 735 735
schedule function prueba:genetica 11s
# lo de Voltaje 0.23: la central nuclear abandonada
forceload add 752 752 815 815
execute in voltaje_espacio:luna run forceload add 928 928 1071 1071
schedule function prueba:central 14s
# Venus: el cohete, la ciudad flotante y lo de abajo
schedule function prueba:venus 13s
# Planeta: un tornado, un terremoto y un tsunami, lejos de todo lo demás
forceload add 1072 1072 1279 1263
schedule function prueba:planeta 15s
# los trozos del Centro de la Tierra, un poco antes de usarlos
schedule function prueba:centro_carga 28s
schedule function prueba:centro 34s
# la infección
schedule function prueba:infeccion_carga 40s
schedule function prueba:infeccion 46s
# la feria
schedule function prueba:feria_carga 46s
schedule function prueba:feria 54s
# las carreras
schedule function prueba:carreras_carga 50s
schedule function prueba:carreras 58s
# la cocina
schedule function prueba:cocina_carga 54s
schedule function prueba:cocina 62s
# el traje
schedule function prueba:heroe_carga 58s
schedule function prueba:heroe 66s
# el enjambre
schedule function prueba:enjambre_carga 62s
schedule function prueba:enjambre 70s
