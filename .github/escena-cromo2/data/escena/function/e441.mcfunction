voltaje_cromo ritmo 20
gamemode survival @a
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
voltaje_cromo poner @a[limit=1] columna_bateria legendario
gamemode creative @a
item replace entity @a hotbar.0 with voltaje_cromo:cuchillas_mantis[voltaje_cromo:calidad="legendario"]
item replace entity @a hotbar.1 with voltaje_cromo:brazos_gorila[voltaje_cromo:calidad="legendario"]
item replace entity @a hotbar.2 with voltaje_cromo:latigo_energia[voltaje_cromo:calidad="legendario"]
item replace entity @a hotbar.3 with voltaje_cromo:lanzamisiles[voltaje_cromo:calidad="raro"]
item replace entity @a hotbar.4 with voltaje_cromo:acelerador[voltaje_cromo:calidad="legendario"]
item replace entity @a hotbar.5 with voltaje_cromo:berserker[voltaje_cromo:calidad="raro"]
item replace entity @a hotbar.6 with voltaje_cromo:cubierta_hackeo[voltaje_cromo:calidad="legendario"]
item replace entity @a hotbar.7 with voltaje_cromo:inhibidor
gamemode survival @a
say ESCENA 441
schedule function escena:e442 18s
