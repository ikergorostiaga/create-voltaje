gamemode survival @a
clear @a
tp @a 4 -60 5.5 180 20
item replace entity @a hotbar.0 with voltaje_espacio:roca_asteroide
item replace entity @a hotbar.1 with voltaje_espacio:nave_minera
item replace entity @a hotbar.2 with voltaje_espacio:terraformador
item replace entity @a hotbar.3 with voltaje_espacio:portal_estelar
say ESCENA 350
schedule function escena:fin 500s
