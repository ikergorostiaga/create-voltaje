execute in voltaje_espacio:orbita if block 6 127 13 minecraft:light_blue_bed run say OK la vivienda trae sus camas
execute in voltaje_espacio:orbita unless block 6 127 13 minecraft:light_blue_bed run say FALLO la vivienda trae sus camas
execute in voltaje_espacio:orbita if block 4 129 18 voltaje:panel_solar_gigante_parte run say OK las alas llevan los paneles enteros
execute in voltaje_espacio:orbita unless block 4 129 18 voltaje:panel_solar_gigante_parte run say FALLO las alas llevan los paneles enteros
execute in voltaje_espacio:orbita if block -11 128 11 voltaje_espacio:cristal_base run say OK y la cúpula es de cristal
execute in voltaje_espacio:orbita unless block -11 128 11 voltaje_espacio:cristal_base run say FALLO y la cúpula es de cristal
execute in voltaje_espacio:orbita if data block 2 126 5 {Cerrada:1b} run say OK la estación entera sigue sin escaparse el aire
execute in voltaje_espacio:orbita unless data block 2 126 5 {Cerrada:1b} run say FALLO la estación entera sigue sin escaparse el aire
execute in voltaje_espacio:orbita run data get block 2 126 5
execute in voltaje_espacio:orbita run setblock 8 129 1 barrel{Items:[{Slot:3,id:"minecraft:diamond",count:7}]}
execute in voltaje_espacio:orbita run setblock 8 129 2 torch
execute in voltaje_espacio:orbita store success score #r prueba run voltaje_espacio recoger 2 128 8
execute if score #r prueba matches 0 run say OK un módulo con otros enganchados no se recoge
execute unless score #r prueba matches 0 run say FALLO un módulo con otros enganchados no se recoge
execute in voltaje_espacio:orbita run voltaje_espacio recoger 4 128 -2
execute in voltaje_espacio:orbita run voltaje_espacio recoger 2 128 15
schedule function prueba:orbita_recoge 5s
