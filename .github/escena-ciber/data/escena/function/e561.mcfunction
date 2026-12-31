ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
execute in minecraft:overworld run tp @a 2.5 -60 -1.5 0 10
item replace entity @a hotbar.0 with voltaje_cromo:filo_datos
item replace entity @a hotbar.1 with voltaje_cromo:pulso
item replace entity @a hotbar.2 with voltaje_cromo:salto_paquete
item replace entity @a hotbar.3 with voltaje_cromo:parche
item replace entity @a hotbar.4 with voltaje_cromo:cubierta
item replace entity @a hotbar.5 with voltaje_cromo:disco_datos
item replace entity @a hotbar.6 with voltaje_cromo:virus_domesticado
item replace entity @a hotbar.7 with voltaje_cromo:sillon_inmersion
item replace entity @a hotbar.8 with voltaje_cromo:cubo_datos
item replace entity @a inventory.0 with voltaje_cromo:red_azul
item replace entity @a inventory.1 with voltaje_cromo:red_roja
item replace entity @a inventory.2 with voltaje_cromo:red_ambar
item replace entity @a inventory.3 with voltaje_cromo:red_morada
item replace entity @a inventory.4 with voltaje_cromo:luz_red_azul
item replace entity @a inventory.5 with voltaje_cromo:luz_red_roja
item replace entity @a inventory.6 with voltaje_cromo:luz_red_ambar
item replace entity @a inventory.7 with voltaje_cromo:luz_red_morada
schedule function escena:e561a 3s
