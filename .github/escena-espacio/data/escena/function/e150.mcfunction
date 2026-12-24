gamemode survival @a
clear @a
tp @a 4 -60 5.5 180 20
item replace entity @a hotbar.0 with voltaje_espacio:cohete_lunar
item replace entity @a hotbar.1 with voltaje_espacio:casco_espacial
item replace entity @a hotbar.2 with voltaje_espacio:generador_oxigeno
item replace entity @a hotbar.3 with voltaje_espacio:generador_gravedad
item replace entity @a hotbar.4 with voltaje_espacio:generador_helio
item replace entity @a hotbar.5 with voltaje_espacio:mena_titanio
say ESCENA 150
schedule function escena:fin 600s
