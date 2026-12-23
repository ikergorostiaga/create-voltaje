# --- Voltaje 0.20 (z de -262 a -210)
# tres estaciones: la Casa, el Puerto (a 60 bloques) y el Mirador, en alto
setblock 0 -60 -240 voltaje:estacion_tubo[facing=south]
fill 0 -59 -240 0 -54 -240 voltaje:tubo_viaje
fill 1 -54 -240 60 -54 -240 voltaje:tubo_viaje
fill 60 -59 -240 60 -55 -240 voltaje:tubo_viaje
setblock 60 -60 -240 voltaje:estacion_tubo[facing=south]
fill 15 -54 -257 15 -54 -241 voltaje:tubo_viaje
fill 11 -55 -260 14 -55 -256 smooth_stone_slab[type=top]
setblock 15 -54 -258 voltaje:estacion_tubo[facing=west]
data merge block 0 -60 -240 {Energy:100000,Nombre:"Casa"}
data merge block 60 -60 -240 {Energy:100000,Nombre:"Puerto"}
data merge block 15 -54 -258 {Energy:0,Nombre:"Mirador"}
fill 24 -60 -244 34 -60 -236 water
fill 25 -61 -243 33 -61 -237 water
fill 40 -60 -243 44 -58 -238 oak_leaves[persistent=true]
# la cocina: una cerrada, otra abierta
fill -2 -61 -218 7 -61 -211 polished_andesite
fill -2 -60 -218 7 -57 -218 white_concrete
setblock 0 -60 -217 voltaje:nevera[facing=south,half=lower]
setblock 0 -59 -217 voltaje:nevera[facing=south,half=upper]
setblock 3 -60 -217 voltaje:nevera[facing=south,half=lower]
setblock 3 -59 -217 voltaje:nevera[facing=south,half=upper]
data merge block 0 -60 -217 {Energy:20000,Items:{Size:36,Items:[{Slot:0,id:"minecraft:apple",count:1},{Slot:1,id:"minecraft:bread",count:1},{Slot:2,id:"minecraft:cooked_beef",count:1},{Slot:3,id:"minecraft:melon_slice",count:1},{Slot:4,id:"minecraft:carrot",count:1},{Slot:5,id:"minecraft:golden_apple",count:1},{Slot:6,id:"minecraft:cookie",count:1},{Slot:7,id:"minecraft:pumpkin_pie",count:1},{Slot:8,id:"minecraft:milk_bucket",count:1},{Slot:9,id:"minecraft:cake",count:1},{Slot:10,id:"minecraft:egg",count:1},{Slot:11,id:"minecraft:sweet_berries",count:1},{Slot:12,id:"minecraft:cooked_chicken",count:1},{Slot:13,id:"minecraft:honey_bottle",count:1},{Slot:14,id:"minecraft:baked_potato",count:1},{Slot:15,id:"minecraft:cooked_cod",count:1},{Slot:16,id:"minecraft:glow_berries",count:1},{Slot:17,id:"minecraft:beetroot",count:1},{Slot:18,id:"minecraft:mushroom_stew",count:1},{Slot:19,id:"minecraft:potato",count:1}]}}
data merge block 3 -60 -217 {Energy:20000,Abierta:1,Items:{Size:36,Items:[{Slot:0,id:"minecraft:apple",count:1},{Slot:1,id:"minecraft:bread",count:1},{Slot:2,id:"minecraft:cooked_beef",count:1},{Slot:3,id:"minecraft:melon_slice",count:1},{Slot:4,id:"minecraft:carrot",count:1},{Slot:5,id:"minecraft:golden_apple",count:1},{Slot:6,id:"minecraft:cookie",count:1},{Slot:7,id:"minecraft:pumpkin_pie",count:1},{Slot:8,id:"minecraft:milk_bucket",count:1},{Slot:9,id:"minecraft:cake",count:1},{Slot:10,id:"minecraft:egg",count:1},{Slot:11,id:"minecraft:sweet_berries",count:1},{Slot:12,id:"minecraft:cooked_chicken",count:1},{Slot:13,id:"minecraft:honey_bottle",count:1},{Slot:14,id:"minecraft:baked_potato",count:1},{Slot:15,id:"minecraft:cooked_cod",count:1},{Slot:16,id:"minecraft:glow_berries",count:1},{Slot:17,id:"minecraft:beetroot",count:1},{Slot:18,id:"minecraft:mushroom_stew",count:1},{Slot:19,id:"minecraft:potato",count:1}]}}
# seis teles, cada una con su canal, y una grande
fill 10 -60 -217 34 -53 -217 stone_bricks
fill 11 -56 -216 13 -55 -216 voltaje:tele[facing=south,activa=true]{Canal:0}
fill 15 -56 -216 17 -55 -216 voltaje:tele[facing=south,activa=true]{Canal:1}
fill 19 -56 -216 21 -55 -216 voltaje:tele[facing=south,activa=true]{Canal:2}
fill 11 -59 -216 13 -58 -216 voltaje:tele[facing=south,activa=true]{Canal:3}
fill 15 -59 -216 17 -58 -216 voltaje:tele[facing=south,activa=true]{Canal:4}
fill 19 -59 -216 21 -58 -216 voltaje:tele[facing=south,activa=true]{Canal:5}
fill 24 -58 -216 31 -54 -216 voltaje:tele[facing=south,activa=true]{Canal:2}
setblock 33 -59 -216 voltaje:tele[facing=south]
# la música
fill 40 -61 -218 52 -61 -211 dark_oak_planks
setblock 46 -60 -216 voltaje:equipo_sonido[facing=south]
setblock 43 -60 -216 voltaje:altavoz[facing=south]
setblock 49 -60 -216 voltaje:altavoz[facing=south]
setblock 49 -59 -216 voltaje:altavoz[facing=south]
data merge block 46 -60 -216 {Energy:40000}
