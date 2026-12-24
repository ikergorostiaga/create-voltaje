summon marker ~ ~ ~ {Tags:["b"]}
fill ~-18 ~ ~-10 ~20 ~10 ~10 air
fill ~-18 ~-1 ~-10 ~20 ~-1 ~10 voltaje_espacio:ladrillos_lunares
fill ~-14 ~-1 ~-6 ~-2 ~4 ~6 voltaje_espacio:panel_base hollow
fill ~-11 ~4 ~-3 ~-5 ~4 ~3 voltaje_espacio:cristal_base
fill ~-8 ~4 ~-3 ~-8 ~4 ~3 voltaje_espacio:luz_base
fill ~-11 ~1 ~-6 ~-5 ~2 ~-6 voltaje_espacio:cristal_base
fill ~-11 ~1 ~6 ~-5 ~2 ~6 voltaje_espacio:cristal_base
fill ~-2 ~-1 ~-2 ~4 ~3 ~2 voltaje_espacio:panel_base hollow
fill ~ ~1 ~-2 ~2 ~1 ~-2 voltaje_espacio:cristal_base
fill ~ ~1 ~2 ~2 ~1 ~2 voltaje_espacio:cristal_base
setblock ~1 ~3 ~ voltaje_espacio:luz_base
fill ~-2 ~ ~-1 ~-2 ~2 ~1 voltaje_espacio:compuerta_esclusa[axis=z]
fill ~4 ~ ~-1 ~4 ~2 ~1 voltaje_espacio:compuerta_esclusa[axis=z]
setblock ~-13 ~ ~-5 voltaje_espacio:generador_oxigeno
data merge block ~-13 ~ ~-5 {Energia:200000,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_lunar",count:8}]}}
setblock ~-13 ~ ~-3 voltaje_espacio:generador_gravedad
data merge block ~-13 ~ ~-3 {Energia:200000,Modo:0,Radio:6}
setblock ~-13 ~ ~-1 voltaje_espacio:huerto_espacial
data merge block ~-13 ~ ~-1 {Energia:60000,Crece:2300,Semilla:{Size:1,Items:[{Slot:0,id:"minecraft:wheat_seeds",count:1}]},Cosecha:{Size:6,Items:[{Slot:0,id:"minecraft:wheat_seeds",count:7}]}}
setblock ~-13 ~ ~0 voltaje_espacio:huerto_espacial
data merge block ~-13 ~ ~0 {Energia:60000,Crece:1200,Semilla:{Size:1,Items:[{Slot:0,id:"minecraft:carrot",count:1}]},Cosecha:{Size:6,Items:[{Slot:0,id:"minecraft:carrot",count:7}]}}
setblock ~-13 ~ ~1 voltaje_espacio:huerto_espacial
data merge block ~-13 ~ ~1 {Energia:60000,Crece:2990,Semilla:{Size:1,Items:[{Slot:0,id:"minecraft:potato",count:1}]},Cosecha:{Size:6,Items:[{Slot:0,id:"minecraft:potato",count:7}]}}
setblock ~-13 ~ ~2 voltaje_espacio:huerto_espacial
data merge block ~-13 ~ ~2 {Energia:60000,Crece:1700,Semilla:{Size:1,Items:[{Slot:0,id:"minecraft:beetroot_seeds",count:1}]},Cosecha:{Size:6,Items:[{Slot:0,id:"minecraft:beetroot_seeds",count:7}]}}
