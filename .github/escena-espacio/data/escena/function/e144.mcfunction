tp @a -23 -60 -14 180 -8
clear @a
item replace entity @a hotbar.0 with voltaje_espacio:cohete_lunar[voltaje_espacio:gasolina=7000]
item replace entity @a hotbar.1 with voltaje_espacio:casco_espacial
item replace entity @a hotbar.2 with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @a hotbar.3 with voltaje_espacio:bombona_oxigeno[voltaje_espacio:oxigeno=300]
item replace entity @a hotbar.4 with voltaje_espacio:helio3
item replace entity @a hotbar.5 with voltaje_espacio:pico_titanio
item replace entity @a hotbar.6 with voltaje_espacio:generador_oxigeno
item replace entity @a hotbar.7 with voltaje_espacio:generador_gravedad
item replace entity @a hotbar.8 with voltaje_espacio:bandera
say ESCENA 144
schedule function escena:e145 26s
