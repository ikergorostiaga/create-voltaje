effect clear @a
gamemode survival @a
clear @a
tp @a 4 -60 5.5 180 20
item replace entity @a hotbar.0 with voltaje_espacio:modulo_nudo
item replace entity @a hotbar.1 with voltaje_espacio:modulo_solar
item replace entity @a hotbar.2 with voltaje_espacio:puerto_acoplamiento
item replace entity @a hotbar.3 with voltaje_espacio:pistola_gravedad[voltaje:energia=100000]
item replace entity @a hotbar.4 with voltaje_espacio:corazon_reina
item replace entity @a hotbar.5 with voltaje_espacio:gelatina_lunar
item replace entity @a hotbar.6 with voltaje_espacio:selenita_spawn_egg
item replace entity @a hotbar.7 with voltaje_espacio:huevo_alienigena
item replace entity @a hotbar.8 with voltaje_espacio:viga_estacion
say ESCENA 257
schedule function escena:e258 22s
