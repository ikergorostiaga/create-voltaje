ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
execute as @a run voltaje_heroe traje @s nada
kill @e[tag=bicho]
kill @e[type=voltaje_heroe:centinela]
gamemode survival @a
time set 4000
kill @e[type=voltaje_heroe:meteorito]
kill @e[type=voltaje_heroe:avion]
kill @e[type=voltaje_heroe:villano]
data merge block 0 -60 0 {Elegido:0,Acero:24,Traje0:{id:"voltaje_heroe:traje_clasico",count:1,components:{"voltaje:energia":1000000,"voltaje_heroe:chapa":260,"voltaje_heroe:modulos":15}},Traje1:{id:"voltaje_heroe:traje_chatarra",count:1,components:{"voltaje:energia":250000,"voltaje_heroe:chapa":60,"voltaje_heroe:modulos":1}}}
tp @a 8.5 -60 -1.1 180 20
item replace entity @a hotbar.0 with voltaje_heroe:traje_clasico
item replace entity @a hotbar.1 with voltaje_heroe:brazalete
item replace entity @a hotbar.2 with voltaje_heroe:nucleo_arco
item replace entity @a hotbar.3 with voltaje_heroe:placa_blindada
item replace entity @a hotbar.4 with voltaje_heroe:nucleo_inestable
item replace entity @a hotbar.5 with voltaje_heroe:modulo_misiles
item replace entity @a hotbar.6 with voltaje_heroe:plataforma_montaje
item replace entity @a hotbar.7 with voltaje_heroe:central_emergencias
item replace entity @a hotbar.8 with voltaje_heroe:estatua_heroe
item replace entity @a inventory.0 with voltaje_heroe:traje_chatarra
item replace entity @a inventory.1 with voltaje_heroe:traje_sombra
item replace entity @a inventory.2 with voltaje_heroe:traje_coloso
item replace entity @a inventory.3 with voltaje_heroe:vitrina_traje
item replace entity @a inventory.4 with voltaje_heroe:modulo_unirrayo
item replace entity @a inventory.5 with voltaje_heroe:modulo_escudo
item replace entity @a inventory.6 with voltaje_heroe:modulo_turbo
item replace entity @a inventory.7 with voltaje_heroe:modulo_centinela
item replace entity @a inventory.8 with voltaje_heroe:modulo_reparacion
item replace entity @a inventory.9 with voltaje_heroe:traje_clasico
item replace entity @a inventory.10 with voltaje_heroe:brazalete
item replace entity @a inventory.11 with voltaje_heroe:nucleo_arco
item replace entity @a inventory.12 with voltaje_heroe:placa_blindada
item replace entity @a inventory.13 with voltaje_heroe:nucleo_inestable
item replace entity @a inventory.14 with voltaje_heroe:modulo_misiles
item replace entity @a inventory.15 with voltaje_heroe:plataforma_montaje
item replace entity @a inventory.16 with voltaje_heroe:central_emergencias
item replace entity @a inventory.17 with voltaje_heroe:estatua_heroe
schedule function escena:e752a 4s
