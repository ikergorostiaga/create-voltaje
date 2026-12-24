# --- Voltaje 0.21 (z de -400 a -273): el salón de recreativos y la pista de la avioneta
fill -42 -61 -293 -24 -55 -281 black_concrete hollow
fill -41 -61 -292 -25 -61 -282 polished_blackstone_bricks
fill -41 -60 -281 -25 -56 -281 black_stained_glass
fill -41 -56 -292 -25 -56 -292 voltaje:neon_morado
fill -41 -60 -286 -41 -60 -282 voltaje:neon_cian
fill -25 -60 -286 -25 -60 -282 voltaje:neon_rosa
setblock -39 -60 -292 voltaje:bateria_creativa
setblock -39 -60 -291 voltaje:maquina_recreativa[facing=south,half=lower]
setblock -39 -59 -291 voltaje:maquina_recreativa[facing=south,half=upper]
setblock -37 -60 -292 voltaje:bateria_creativa
setblock -37 -60 -291 voltaje:maquina_recreativa[facing=south,half=lower]
setblock -37 -59 -291 voltaje:maquina_recreativa[facing=south,half=upper]
setblock -35 -60 -292 voltaje:bateria_creativa
setblock -35 -60 -291 voltaje:maquina_recreativa[facing=south,half=lower]
setblock -35 -59 -291 voltaje:maquina_recreativa[facing=south,half=upper]
setblock -33 -60 -292 voltaje:bateria_creativa
setblock -33 -60 -291 voltaje:maquina_recreativa[facing=south,half=lower]
setblock -33 -59 -291 voltaje:maquina_recreativa[facing=south,half=upper]
setblock -31 -60 -292 voltaje:bateria_creativa
setblock -31 -60 -291 voltaje:maquina_recreativa[facing=south,half=lower]
setblock -31 -59 -291 voltaje:maquina_recreativa[facing=south,half=upper]
setblock -28 -60 -291 voltaje:maquina_recreativa[facing=south,half=lower]
setblock -28 -59 -291 voltaje:maquina_recreativa[facing=south,half=upper]
data merge block -35 -60 -291 {Records:[[{Nombre:"iker",Puntos:4200},{Nombre:"Alex",Puntos:3100},{Nombre:"Steve",Puntos:900}],[{Nombre:"Alex",Puntos:151800}],[],[{Nombre:"iker",Puntos:2480},{Nombre:"Steve",Puntos:310}],[{Nombre:"Steve",Puntos:1}]]}
fill 16 -61 -372 24 -61 -290 gray_concrete
fill 20 -61 -296 20 -61 -292 white_concrete
fill 20 -61 -304 20 -61 -300 white_concrete
fill 20 -61 -312 20 -61 -308 white_concrete
fill 20 -61 -320 20 -61 -316 white_concrete
fill 20 -61 -328 20 -61 -324 white_concrete
fill 20 -61 -336 20 -61 -332 white_concrete
fill 20 -61 -344 20 -61 -340 white_concrete
fill 20 -61 -352 20 -61 -348 white_concrete
fill 20 -61 -360 20 -61 -356 white_concrete
fill 20 -61 -368 20 -61 -364 white_concrete
setblock 14 -60 -290 voltaje:foco
setblock 26 -60 -290 voltaje:foco
setblock 14 -60 -310 voltaje:foco
setblock 26 -60 -310 voltaje:foco
setblock 14 -60 -330 voltaje:foco
setblock 26 -60 -330 voltaje:foco
setblock 14 -60 -350 voltaje:foco
setblock 26 -60 -350 voltaje:foco
setblock 14 -60 -370 voltaje:foco
setblock 26 -60 -370 voltaje:foco
place feature minecraft:oak 4 -60 -310
place feature minecraft:birch 8 -60 -322
place feature minecraft:oak 36 -60 -306
place feature minecraft:fancy_oak 40 -60 -325
place feature minecraft:birch 33 -60 -340
place feature minecraft:oak 2 -60 -345
place feature minecraft:oak 44 -60 -350
place feature minecraft:birch -4 -60 -330
place feature minecraft:fancy_oak 6 -60 -362
place feature minecraft:oak 35 -60 -372
setblock 27 -60 -296 voltaje:poste_carga
setblock 28 -60 -296 voltaje:bateria_creativa
summon voltaje:avioneta 20.5 -60 -296 {Tags:["avi"],Rotation:[180f,0f],Energia:1200000}
summon voltaje:avioneta 34.5 -60 -290 {Tags:["avi2"],Rotation:[140f,0f],Energia:1200000}
