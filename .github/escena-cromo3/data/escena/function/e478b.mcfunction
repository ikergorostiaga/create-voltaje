fill -63 -59 -60 -57 -53 -60 voltaje_espacio:casco_estacion
setblock -60 -56 -60 voltaje_espacio:puerto_acoplamiento[facing=south]
setblock -60 -56 -61 dispenser[facing=south]{Items:[{Slot:0,id:"voltaje_espacio:modulo_vivienda",count:1}]}
setblock -60 -56 -62 redstone_block
item replace entity @a hotbar.0 with create:wrench
tp @a -52.8 -60 -53.5 90 -14
say ESCENA 478
schedule function escena:fin 32s
