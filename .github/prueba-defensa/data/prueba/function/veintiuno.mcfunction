# --- Voltaje 0.21: la recreativa y la avioneta
# una con energía por la mitad de arriba, otra sin nada, y otra que se rompe por arriba
setblock 230 -60 202 voltaje:maquina_recreativa[facing=south,half=lower]
setblock 230 -59 202 voltaje:maquina_recreativa[facing=south,half=upper]
setblock 230 -59 201 voltaje:bateria_creativa
data merge block 230 -60 202 {Records:[[{Nombre:"iker",Puntos:500}],[],[],[],[{Nombre:"iker",Puntos:7}]]}
setblock 234 -60 202 voltaje:maquina_recreativa[facing=south,half=lower]
setblock 234 -59 202 voltaje:maquina_recreativa[facing=south,half=upper]
setblock 234 -60 208 voltaje:maquina_recreativa[facing=south,half=lower]
setblock 234 -59 208 voltaje:maquina_recreativa[facing=south,half=upper]
# una avioneta a tope de motor, con un piloto que mira hacia arriba
summon voltaje:avioneta 408 -60 404 {Tags:["avi","luna"],Rotation:[0f,0f],Energia:1000000,Gas:1f,Passengers:[{id:"minecraft:villager",NoAI:1b,Tags:["luna","piloto"],Rotation:[0f,-12f]}]}
# otra igual, pero sin batería
summon voltaje:avioneta 420 -60 404 {Tags:["avi_vacia","luna"],Rotation:[0f,0f],Energia:0,Gas:1f,Passengers:[{id:"minecraft:villager",NoAI:1b,Tags:["luna"],Rotation:[0f,-12f]}]}
# otra en el aire, sin nadie y sin motor
summon voltaje:avioneta 432 40 404 {Tags:["avi_planea","luna"],Rotation:[0f,0f],Energia:0,Velocidad:1.0d}
# y otra vacía al lado de un poste de carga
setblock 440 -60 410 voltaje:poste_carga
setblock 441 -60 410 voltaje:bateria_creativa
summon voltaje:avioneta 438 -60 410 {Tags:["avi_carga","luna"],Rotation:[0f,0f],Energia:0}
schedule function prueba:veintiuno_pronto 2s
schedule function prueba:veintiuno_mirar 6s
