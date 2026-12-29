voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
gamemode survival @a
item replace entity @a hotbar.0 with voltaje_cromo:moto_neon
item replace entity @a hotbar.1 with voltaje_cromo:contacto
tp @a 0.5 -60 0.5 0 0
say ESCENA 472
schedule function escena:fin 200s
