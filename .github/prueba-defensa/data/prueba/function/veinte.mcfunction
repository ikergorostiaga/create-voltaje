# --- Voltaje 0.20: la nevera, la tele, la música y los tubos
# una tolva llena la nevera, pero solo de comida
setblock 201 -60 202 voltaje:nevera[facing=south,half=lower]
setblock 201 -59 202 voltaje:nevera[facing=south,half=upper]
data merge block 201 -60 202 {Energy:20000}
setblock 200 -60 202 hopper[facing=east]{Items:[{Slot:0b,id:"minecraft:apple",count:3},{Slot:1b,id:"minecraft:cobblestone",count:3}]}
setblock 206 -60 202 voltaje:nevera[facing=south,half=lower]
setblock 206 -59 202 voltaje:nevera[facing=south,half=upper]
# seis teles juntas, con la señal en una esquina
fill 210 -60 202 212 -59 202 voltaje:tele[facing=south]
setblock 210 -60 201 redstone_block
# un disco, con un altavoz a 20 bloques y otro demasiado lejos para el sonido, pero no para el equipo
setblock 202 -60 210 voltaje:equipo_sonido[facing=south]
setblock 222 -60 210 voltaje:altavoz[facing=south]
data merge block 202 -60 210 {Energy:40000,Items:{Size:9,Items:[{Slot:4,id:"minecraft:music_disc_cat",count:1}]}}
setblock 202 -60 209 redstone_block
# dos estaciones y su tubo
setblock 200 -60 230 voltaje:estacion_tubo[facing=south]
setblock 220 -60 230 voltaje:estacion_tubo[facing=south]
fill 200 -59 230 200 -56 230 voltaje:tubo_viaje
fill 201 -56 230 220 -56 230 voltaje:tubo_viaje
fill 220 -59 230 220 -57 230 voltaje:tubo_viaje
data merge block 200 -60 230 {Energy:50000,Nombre:"Casa"}
summon voltaje:viajero 200 -60 230 {Camino:[L;54975582334916L,54975582334920L,60473140473800L,60473140473796L],Passengers:[{id:"minecraft:villager",NoAI:1b,Tags:["viaja"]}]}
schedule function prueba:veinte_pronto 1s
schedule function prueba:veinte_mirar 6s
schedule function prueba:veinte_calla 7s
