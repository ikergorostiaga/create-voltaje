summon marker ~ ~ ~ {Tags:["s"]}
fill ~-14 ~ ~-12 ~16 ~9 ~12 air
fill ~-14 ~-1 ~-12 ~16 ~-1 ~12 voltaje_espacio:ladrillos_lunares
fill ~-7 ~-1 ~-5 ~6 ~3 ~5 voltaje_espacio:panel_base hollow
fill ~-5 ~3 ~-3 ~4 ~3 ~3 voltaje_espacio:cristal_base
fill ~-3 ~3 ~ ~-3 ~3 ~ voltaje_espacio:luz_base
fill ~2 ~3 ~ ~2 ~3 ~ voltaje_espacio:luz_base
fill ~-5 ~1 ~-5 ~4 ~1 ~-5 voltaje_espacio:cristal_base
fill ~-5 ~1 ~5 ~4 ~1 ~5 voltaje_espacio:cristal_base
setblock ~6 ~ ~ iron_door[facing=east,half=lower]
setblock ~6 ~1 ~ iron_door[facing=east,half=upper]
setblock ~-5 ~ ~0 voltaje_espacio:generador_oxigeno
data merge block ~-5 ~ ~0 {Energia:200000,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_lunar",count:8}]}}
