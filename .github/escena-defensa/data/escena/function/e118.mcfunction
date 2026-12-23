execute if block 49 -59 -216 voltaje:altavoz[activa=true] run say OK suenan los altavoces
execute unless block 49 -59 -216 voltaje:altavoz[activa=true] run say FALLO suenan los altavoces
gamemode survival @a
clear @a
item replace entity @a hotbar.0 with voltaje:tubo_viaje
item replace entity @a hotbar.1 with voltaje:estacion_tubo
item replace entity @a hotbar.2 with voltaje:nevera
item replace entity @a hotbar.3 with voltaje:tele
item replace entity @a hotbar.4 with voltaje:equipo_sonido
item replace entity @a hotbar.5 with voltaje:altavoz
say ESCENA 118
schedule function escena:fin20 14s
