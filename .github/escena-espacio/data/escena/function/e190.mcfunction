gamemode survival @a
clear @a
tp @a 4 -60 5.5 180 20
item replace entity @a hotbar.0 with voltaje_espacio:compuerta_esclusa
item replace entity @a hotbar.1 with voltaje_espacio:huerto_espacial
item replace entity @a hotbar.2 with voltaje_espacio:rover
item replace entity @a hotbar.3 with voltaje_espacio:propulsores_espaciales
item replace entity @a hotbar.4 with voltaje_espacio:generador_gravedad
say ESCENA 190
schedule function escena:fin 420s
