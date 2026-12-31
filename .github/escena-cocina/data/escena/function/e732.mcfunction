ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
gamemode survival @a
time set 4000
tp @a 0.5 -60 9.5 180 5
item replace entity @a hotbar.0 with voltaje_cocina:cuchillo
item replace entity @a hotbar.1 with voltaje_cocina:sarten
item replace entity @a hotbar.2 with voltaje_cocina:olla
item replace entity @a hotbar.3 with voltaje_cocina:recetario
item replace entity @a hotbar.4 with voltaje_cocina:robot_camarero
item replace entity @a hotbar.5 with voltaje_cocina:hamburguesa
item replace entity @a hotbar.6 with voltaje_cocina:pizza
item replace entity @a hotbar.7 with voltaje_cocina:tarta_tesla
item replace entity @a hotbar.8 with voltaje_cocina:encimera
item replace entity @a inventory.0 with voltaje_cocina:cocina_electrica
item replace entity @a inventory.1 with voltaje_cocina:freidora
item replace entity @a inventory.2 with voltaje_cocina:horno_pizza
item replace entity @a inventory.3 with voltaje_cocina:pase
item replace entity @a inventory.4 with voltaje_cocina:robot_cocinero
item replace entity @a inventory.5 with voltaje_cocina:caja_registradora
item replace entity @a inventory.6 with voltaje_cocina:pantalla_pedidos
item replace entity @a inventory.7 with voltaje_cocina:mesa
item replace entity @a inventory.8 with voltaje_cocina:silla
item replace entity @a inventory.9 with voltaje_cocina:lampara_comedor
item replace entity @a inventory.10 with voltaje_cocina:campana_extractora
item replace entity @a inventory.11 with voltaje_cocina:estrella_voltaje
item replace entity @a inventory.12 with voltaje_cocina:azulejo_cocina
item replace entity @a inventory.13 with voltaje_cocina:suelo_damero
item replace entity @a inventory.14 with voltaje_cocina:gorro_chef
item replace entity @a inventory.15 with voltaje_cocina:plato
item replace entity @a inventory.16 with voltaje_cocina:tentaculo
item replace entity @a inventory.17 with voltaje_cocina:comida_quemada
item replace entity @a inventory.18 with voltaje_cocina:ensalada
item replace entity @a inventory.19 with voltaje_cocina:hamburguesa
item replace entity @a inventory.20 with voltaje_cocina:tacos
item replace entity @a inventory.21 with voltaje_cocina:sushi
item replace entity @a inventory.22 with voltaje_cocina:helado
item replace entity @a inventory.23 with voltaje_cocina:tortilla
item replace entity @a inventory.24 with voltaje_cocina:paella
item replace entity @a inventory.25 with voltaje_cocina:pulpo
item replace entity @a inventory.26 with voltaje_cocina:crema_setas
item replace entity @a armor.head with voltaje_cocina:gorro_chef
schedule function escena:e732a 3s
