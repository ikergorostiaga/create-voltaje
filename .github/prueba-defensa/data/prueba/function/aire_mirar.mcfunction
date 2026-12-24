execute in voltaje_espacio:luna if block -59 221 41 voltaje_espacio:generador_oxigeno{Cerrada:1b,Marcha:1b} run say OK la habitación está cerrada, con cable, cristal fino, trampilla y puerta
execute in voltaje_espacio:luna unless block -59 221 41 voltaje_espacio:generador_oxigeno{Cerrada:1b,Marcha:1b} run say FALLO la habitación está cerrada, con cable, cristal fino, trampilla y puerta
execute in voltaje_espacio:luna if block -59 221 41 voltaje_espacio:generador_oxigeno{Volumen:179,Llena:179,Activos:1} run say OK y se llena entera
execute in voltaje_espacio:luna unless block -59 221 41 voltaje_espacio:generador_oxigeno{Volumen:179,Llena:179,Activos:1} run say FALLO y se llena entera
execute in voltaje_espacio:luna if entity @e[tag=lejos,nbt={Health:20.0f}] run say OK en la otra punta se respira
execute in voltaje_espacio:luna unless entity @e[tag=lejos,nbt={Health:20.0f}] run say FALLO en la otra punta se respira
execute in voltaje_espacio:luna if block -59 221 50 voltaje_espacio:generador_oxigeno{Volumen:299,Llena:200,Activos:1} run say OK un generador llena 200 bloques
execute in voltaje_espacio:luna unless block -59 221 50 voltaje_espacio:generador_oxigeno{Volumen:299,Llena:200,Activos:1} run say FALLO un generador llena 200 bloques
execute in voltaje_espacio:luna if entity @e[tag=cerca,nbt={Health:20.0f}] run say OK cerca del generador se respira
execute in voltaje_espacio:luna unless entity @e[tag=cerca,nbt={Health:20.0f}] run say FALLO cerca del generador se respira
execute in voltaje_espacio:luna unless entity @e[tag=sinllenar,nbt={Health:20.0f}] run say OK lo que falta por llenar no tiene aire
execute in voltaje_espacio:luna if entity @e[tag=sinllenar,nbt={Health:20.0f}] run say FALLO lo que falta por llenar no tiene aire
execute in voltaje_espacio:luna if block -43 221 41 voltaje_espacio:generador_oxigeno{Cerrada:0b,Marcha:1b} run say OK con un agujero no está cerrada
execute in voltaje_espacio:luna unless block -43 221 41 voltaje_espacio:generador_oxigeno{Cerrada:0b,Marcha:1b} run say FALLO con un agujero no está cerrada
execute in voltaje_espacio:luna if block -43 221 50 voltaje_espacio:generador_oxigeno{Cerrada:1b,Activos:1} run say OK dos habitaciones con una puerta en medio
execute in voltaje_espacio:luna unless block -43 221 50 voltaje_espacio:generador_oxigeno{Cerrada:1b,Activos:1} run say FALLO dos habitaciones con una puerta en medio
execute in voltaje_espacio:luna if block -43 221 50 voltaje_espacio:generador_oxigeno{Volumen:91,Llena:91} run say OK cuentan juntas
execute in voltaje_espacio:luna unless block -43 221 50 voltaje_espacio:generador_oxigeno{Volumen:91,Llena:91} run say FALLO cuentan juntas
execute in voltaje_espacio:luna if entity @e[tag=alotrolado,nbt={Health:20.0f}] run say OK y se respira al otro lado de la puerta
execute in voltaje_espacio:luna unless entity @e[tag=alotrolado,nbt={Health:20.0f}] run say FALLO y se respira al otro lado de la puerta
execute in voltaje_espacio:luna if block -33 221 52 voltaje_espacio:generador_oxigeno{Cerrada:1b,Volumen:74,Activos:1} run say OK metido en la pared llena por dentro
execute in voltaje_espacio:luna unless block -33 221 52 voltaje_espacio:generador_oxigeno{Cerrada:1b,Volumen:74,Activos:1} run say FALLO metido en la pared llena por dentro
execute in voltaje_espacio:luna run data get block -59 221 41
execute in voltaje_espacio:luna run data get block -59 221 50
execute in voltaje_espacio:luna run data get block -43 221 41
execute in voltaje_espacio:luna run data get block -43 221 50
execute in voltaje_espacio:luna run data get block -33 221 52
execute in voltaje_espacio:luna run setblock -50 221 50 voltaje_espacio:generador_oxigeno
execute in voltaje_espacio:luna run data merge block -50 221 50 {Energia:200000,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_lunar",count:3}]}}
execute in voltaje_espacio:luna run setblock -47 221 43 iron_door[facing=east,half=lower,open=true]
execute in voltaje_espacio:luna run setblock -47 222 43 iron_door[facing=east,half=upper,open=true]
execute in voltaje_espacio:luna run setblock -38 222 43 voltaje_espacio:cristal_base
execute in voltaje_espacio:luna run data merge block -30 221 52 {Energia:200000}
schedule function prueba:aire_abierta 4s
schedule function prueba:aire_fin 13s
