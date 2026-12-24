execute in voltaje_espacio:luna run fill -14 0 -24 -6 120 -16 air replace voltaje_espacio:cristal_helio
execute in voltaje_espacio:luna run function escena:busca
execute at @e[tag=capullo,limit=1] run tp @a ~9 ~4 ~9 facing ~ ~1 ~
say ESCENA 266
schedule function escena:e267 9s
