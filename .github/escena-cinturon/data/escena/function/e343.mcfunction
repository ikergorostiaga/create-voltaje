gamemode creative @a
clear @a
effect clear @a
time set 3500
# de frente al escalón de la consola: lo que hay más arriba es el hueco del aro
execute at @e[tag=casa] run tp @a ~ ~ ~-3.4 0 28
say ESCENA 343
schedule function escena:e344 30s
