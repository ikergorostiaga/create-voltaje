execute in voltaje_espacio:orbita run setblock 2 128 11 air
execute in voltaje_espacio:orbita run setblock 1 128 11 air
execute in voltaje_espacio:orbita run setblock -2 128 11 air
execute in voltaje_espacio:orbita run setblock -1 128 11 air
execute in voltaje_espacio:orbita run setblock -2 128 1 air
execute in voltaje_espacio:orbita run setblock -1 128 1 air
execute in voltaje_espacio:orbita run tp @a 33 146 41 facing 0 127 6
say ESCENA 249
schedule function escena:e250 8s
