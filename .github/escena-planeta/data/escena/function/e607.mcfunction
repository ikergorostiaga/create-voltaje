ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
execute as @a at @s run voltaje_planeta parar
weather clear
gamemode survival @a
tp @a 1 -60 4 facing 1 -59 20
item replace entity @a hotbar.0 with voltaje_planeta:sonda_tornados
item replace entity @a hotbar.1 with voltaje_planeta:datos_tormenta
item replace entity @a hotbar.2 with voltaje_planeta:cristal_sismico
item replace entity @a hotbar.3 with voltaje_planeta:tornado_embotellado
item replace entity @a hotbar.4 with voltaje_planeta:estacion_alertas
item replace entity @a hotbar.5 with voltaje_planeta:sismografo
item replace entity @a hotbar.6 with voltaje_planeta:estabilizador
item replace entity @a hotbar.7 with voltaje_planeta:generador_desastres
item replace entity @a hotbar.8 with voltaje_planeta:cumulo_sismico
item replace entity @a inventory.0 with voltaje_planeta:hormigon_armado
item replace entity @a inventory.1 with voltaje_planeta:escaleras_hormigon_armado
item replace entity @a inventory.2 with voltaje_planeta:losa_hormigon_armado
item replace entity @a inventory.3 with voltaje_planeta:caja_naufragio
schedule function escena:e607a 3s
