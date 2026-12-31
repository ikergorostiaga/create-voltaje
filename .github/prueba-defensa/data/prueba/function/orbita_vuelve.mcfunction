execute in voltaje_espacio:orbita if block 0 129 19 barrel{Items:[{Slot:3b,id:"minecraft:diamond",count:7}]} run say OK desplegado hacia otro lado trae sus cosas
execute in voltaje_espacio:orbita unless block 0 129 19 barrel{Items:[{Slot:3b,id:"minecraft:diamond",count:7}]} run say FALLO desplegado hacia otro lado trae sus cosas
execute in voltaje_espacio:orbita if block 2 127 18 voltaje_espacio:huerto_espacial run say OK y sus huertos
execute in voltaje_espacio:orbita unless block 2 127 18 voltaje_espacio:huerto_espacial run say FALLO y sus huertos
execute in voltaje_espacio:orbita if block 0 128 14 air run say OK y se abre el paso otra vez
execute in voltaje_espacio:orbita unless block 0 128 14 air run say FALLO y se abre el paso otra vez
execute in voltaje_espacio:orbita run data get block 2 126 5 Cerrada
execute in voltaje_espacio:orbita positioned 2 128 8 run kill @e[type=item,distance=..200]
kill @e[tag=corb]
kill @e[tag=flota]
execute in voltaje_espacio:orbita run forceload remove all
forceload remove 340 340 371 371
say OK (dato) lo de la estación está visto
