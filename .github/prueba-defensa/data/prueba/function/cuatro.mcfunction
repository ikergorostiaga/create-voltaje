# --- lo nuevo de la 0.4.0
fill -60 -60 88 70 -52 108 air
# suelo falso sobre un foso, con un zombi encima que no anda; y una vaca, que no lo abre
fill -52 -63 92 -48 -62 96 air
fill -51 -61 93 -49 -61 95 voltaje_defensa:suelo_falso
summon zombie -50 -60 94 {Tags:["suelo"],attributes:[{id:"minecraft:generic.movement_speed",base:0}]}
fill -52 -63 100 -48 -62 104 air
fill -51 -61 101 -49 -61 103 voltaje_defensa:suelo_falso
summon cow -50 -60 102 {Tags:["suelo_vaca"],attributes:[{id:"minecraft:generic.movement_speed",base:0}]}
# prensa en el techo
setblock -40 -57 95 voltaje_defensa:prensa_trampa[facing=down]
data merge block -40 -57 95 {Energy:20000}
summon zombie -40 -60 95 {NoAI:1b,Tags:["prensa"]}
setblock -36 -57 95 voltaje_defensa:prensa_trampa[facing=down]
data merge block -36 -57 95 {Energy:20000}
summon cow -36 -60 95 {NoAI:1b,Tags:["prensa_vaca"]}
# puente de 3x4, con la bisagra en z=95
fill -30 -60 95 -28 -60 98 voltaje_defensa:puente_levadizo[facing=south]
# con agua pegada: no se lo tiene que llevar
fill -30 -60 99 -28 -60 100 stone
setblock -29 -60 99 water
summon zombie -29 -59 97 {Tags:["puente"],attributes:[{id:"minecraft:generic.movement_speed",base:0}]}
# botón del pánico: una puerta y una trampilla abiertas, un portón abierto, una sirena y un foco sin energía
setblock 0 -60 95 oak_door[facing=north,half=lower,open=true]
setblock 0 -59 95 oak_door[facing=north,half=upper,open=true]
setblock 3 -60 95 oak_trapdoor[half=top,open=true]
setblock 6 -60 95 oak_fence_gate[open=true]
setblock 9 -60 95 voltaje:sirena
setblock 12 -60 95 voltaje:foco
setblock 0 -60 100 voltaje_defensa:boton_panico[facing=up]
# cápsula
summon voltaje_defensa:capsula_bunker 30.5 -57 95.5
# vehículos nuevos
summon voltaje_defensa:helicoptero 55 -60 95 {Tags:["heli"]}
fill 58 -62 100 68 -61 106 water
summon voltaje_defensa:submarino 63 -61 103 {Tags:["sub"]}
schedule function prueba:cuatro_pulsar 3s
schedule function prueba:cuatro_mirar 8s
