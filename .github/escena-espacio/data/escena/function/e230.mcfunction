gamemode survival @a
clear @a
tp @a 4 -60 5.5 180 20
item replace entity @a hotbar.0 with voltaje_espacio:cohete_marciano
item replace entity @a hotbar.1 with voltaje_espacio:torre_carga
item replace entity @a hotbar.2 with voltaje_espacio:mena_hematites
say ESCENA 230
schedule function escena:fin 420s
