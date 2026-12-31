ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
execute in minecraft:overworld run tp @a 0.5 -60 0.5 0 0
item replace entity @a hotbar.0 with voltaje_cromo:telefono
item replace entity @a hotbar.1 with voltaje_cromo:credito
item replace entity @a hotbar.2 with voltaje_cromo:fideos_neon
item replace entity @a hotbar.3 with voltaje_cromo:refresco
item replace entity @a hotbar.4 with voltaje_cromo:paquete
item replace entity @a hotbar.5 with voltaje_cromo:chip_datos
item replace entity @a hotbar.6 with voltaje_cromo:paraguas_neon
item replace entity @a hotbar.7 with voltaje_cromo:aerocoche
item replace entity @a hotbar.8 with voltaje_cromo:cajero
item replace entity @a inventory.0 with voltaje_cromo:maquina_bebidas
item replace entity @a inventory.1 with voltaje_cromo:anuncio
item replace entity @a inventory.2 with voltaje_cromo:placa_elevadora
item replace entity @a inventory.3 with voltaje_cromo:luz_neon_rosa
item replace entity @a inventory.4 with voltaje_cromo:luz_neon_cian
item replace entity @a inventory.5 with voltaje_cromo:ventana_oficina
item replace entity @a inventory.6 with voltaje_cromo:ventana_vivienda
item replace entity @a inventory.7 with voltaje_cromo:ventana_nave
item replace entity @a inventory.8 with voltaje_cromo:panel_ciudad
item replace entity @a inventory.9 with voltaje_cromo:hormigon_ciudad
item replace entity @a inventory.10 with voltaje_cromo:chapa_oxidada
item replace entity @a inventory.11 with voltaje_cromo:acera_ciudad
item replace entity @a inventory.12 with voltaje_cromo:asfalto
item replace entity @a inventory.13 with voltaje_cromo:rejilla_vapor
item replace entity @a inventory.14 with voltaje_cromo:caja_fuerte
item replace entity @a weapon.offhand with voltaje_cromo:paraguas_neon
schedule function escena:e543p 5s
