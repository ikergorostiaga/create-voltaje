# --- 0.4.0 (z de -192 a -113)
summon voltaje_defensa:helicoptero 0 -60 -150 {Energia:800000,Vida:200,Balas:200,Pesada:16,Rotation:[150f,0f],Tags:["heli"]}
# una piscina de cristal para el submarino
fill 10 -61 -172 34 -61 -146 sand
fill 10 -60 -172 34 -51 -146 glass hollow
fill 11 -60 -171 33 -52 -147 water
setblock 14 -60 -160 fire_coral_block
setblock 28 -60 -163 tube_coral_block
setblock 20 -60 -168 brain_coral_block
fill 12 -60 -156 14 -60 -154 seagrass
fill 26 -60 -152 30 -60 -150 seagrass
summon voltaje_defensa:submarino 22 -57 -155 {Energia:600000,Vida:250,Balas:200,Pesada:8,Rotation:[180f,0f],Tags:["sub"]}
# trampas: un suelo falso sobre un foso, la prensa, el puente y el botón
fill -40 -60 -160 -32 -58 -152 stone_bricks
fill -38 -60 -158 -34 -58 -154 air
fill -38 -58 -158 -34 -58 -154 voltaje_defensa:suelo_falso
fill -38 -60 -158 -34 -60 -154 voltaje_defensa:pinchos_electricos
fill -28 -60 -156 -24 -56 -156 voltaje_defensa:muro_blindado
fill -28 -56 -155 -24 -56 -155 voltaje_defensa:muro_blindado
setblock -26 -56 -155 voltaje_defensa:prensa_trampa[facing=down]
data merge block -26 -56 -155 {Energy:20000}
fill -20 -60 -170 -10 -60 -150 stone_bricks
fill -20 -60 -164 -10 -60 -158 water
fill -17 -60 -157 -13 -60 -157 stone_bricks
fill -17 -60 -163 -13 -60 -157 voltaje_defensa:puente_levadizo[facing=north]
fill -20 -59 -157 -18 -55 -157 voltaje_defensa:muro_blindado
fill -12 -59 -157 -10 -55 -157 voltaje_defensa:muro_blindado
fill -4 -60 -170 6 -57 -170 voltaje_defensa:muro_blindado
setblock 0 -60 -170 voltaje_defensa:puerta_blindada[half=lower,facing=south,open=true]
setblock 0 -59 -170 voltaje_defensa:puerta_blindada[half=upper,facing=south,open=true]
fill 3 -60 -170 3 -58 -170 voltaje_defensa:rejilla_blindada
setblock -3 -56 -170 voltaje:foco
setblock 5 -56 -170 voltaje:foco
setblock 1 -56 -170 voltaje:sirena
setblock -2 -59 -169 voltaje_defensa:boton_panico[facing=south]
