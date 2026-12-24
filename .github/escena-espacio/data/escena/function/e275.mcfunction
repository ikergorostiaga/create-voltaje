gamemode survival @a
clear @a
tp @a 4 -60 5.5 180 20
item replace entity @a hotbar.0 with voltaje_espacio:modulo_nudo
item replace entity @a hotbar.1 with voltaje_espacio:quitina
item replace entity @a hotbar.2 with voltaje_espacio:pistola_gravedad
say ESCENA 275
schedule function escena:fin 420s
