execute in voltaje_espacio:orbita if block 6 127 13 minecraft:light_blue_bed run say OK la vivienda trae sus camas
execute in voltaje_espacio:orbita unless block 6 127 13 minecraft:light_blue_bed run say FALLO la vivienda trae sus camas
execute in voltaje_espacio:orbita if block 4 129 18 voltaje:panel_solar_gigante_parte run say OK las alas llevan los paneles enteros
execute in voltaje_espacio:orbita unless block 4 129 18 voltaje:panel_solar_gigante_parte run say FALLO las alas llevan los paneles enteros
execute in voltaje_espacio:orbita if block -11 128 11 voltaje_espacio:cristal_base run say OK y la cúpula es de cristal
execute in voltaje_espacio:orbita unless block -11 128 11 voltaje_espacio:cristal_base run say FALLO y la cúpula es de cristal
execute in voltaje_espacio:orbita if data block 2 126 5 {Cerrada:1b} run say OK la estación entera sigue sin escaparse el aire
execute in voltaje_espacio:orbita unless data block 2 126 5 {Cerrada:1b} run say FALLO la estación entera sigue sin escaparse el aire
execute in voltaje_espacio:orbita run data get block 2 126 5
kill @e[tag=corb]
kill @e[tag=flota]
execute in voltaje_espacio:orbita run forceload remove all
forceload remove 340 340 371 371
say OK (dato) lo de la estación está visto
