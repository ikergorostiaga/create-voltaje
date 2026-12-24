summon marker ~ ~ ~ {Tags:["bm"]}
fill ~-7 ~ ~-6 ~7 ~8 ~6 air
fill ~-7 ~-1 ~-6 ~7 ~-1 ~6 voltaje_espacio:ladrillos_marcianos
fill ~-5 ~-1 ~-4 ~1 ~3 ~4 voltaje_espacio:panel_base hollow
fill ~-4 ~3 ~-3 ~ ~3 ~3 voltaje_espacio:cristal_base
fill ~-2 ~3 ~-3 ~-2 ~3 ~3 voltaje_espacio:luz_base
fill ~-4 ~1 ~-4 ~ ~2 ~-4 voltaje_espacio:cristal_base
fill ~-4 ~1 ~4 ~ ~2 ~4 voltaje_espacio:cristal_base
fill ~1 ~ ~ ~1 ~1 ~ voltaje_espacio:compuerta_esclusa[axis=z]
setblock ~-4 ~ ~-3 voltaje_espacio:generador_oxigeno
data merge block ~-4 ~ ~-3 {Energia:200000,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_lunar",count:8}]}}
setblock ~4 ~ ~-3 voltaje:panel_solar
setblock ~5 ~ ~-3 voltaje:panel_solar
setblock ~4 ~ ~3 voltaje_espacio:bandera[facing=east]{Color:1}
fill ~4 ~-1 ~-1 ~6 ~-1 ~1 voltaje_espacio:hielo_seco
