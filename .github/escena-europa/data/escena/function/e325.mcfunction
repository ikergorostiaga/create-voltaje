gamemode survival @a
clear @a
tp @a 4 -60 5.5 180 20
item replace entity @a hotbar.0 with voltaje_espacio:hielo_rojizo
item replace entity @a hotbar.1 with voltaje_espacio:batiscafo
item replace entity @a hotbar.2 with voltaje_espacio:generador_hidrotermal
item replace entity @a hotbar.3 with voltaje_espacio:baliza_sonar
say ESCENA 325
schedule function escena:fin 500s
