ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
voltaje_espacio venus ir @a[limit=1] ciudad 0 0.1 -9
execute as @a at @s run tp @s ~ ~ ~ 160 6
item replace entity @a armor.head with voltaje_espacio:casco_espacial[voltaje_espacio:termico=true]
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:termico=true]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales[voltaje_espacio:termico=true]
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales[voltaje_espacio:termico=true]
item replace entity @a hotbar.0 with voltaje_espacio:cristal_bismuto
item replace entity @a hotbar.1 with voltaje_espacio:lingote_bismuto
item replace entity @a hotbar.2 with voltaje_espacio:placa_termica
item replace entity @a hotbar.3 with voltaje_espacio:capsula_frio
item replace entity @a hotbar.4 with voltaje_espacio:martillo_volcanico
item replace entity @a hotbar.5 with voltaje_espacio:globo_venusiano
item replace entity @a hotbar.6 with voltaje_espacio:plancton_nubes
item replace entity @a hotbar.7 with voltaje_espacio:caparazon_escoria
item replace entity @a hotbar.8 with voltaje_espacio:corazon_magma
item replace entity @a inventory.0 with voltaje_espacio:cabrestante
item replace entity @a inventory.1 with voltaje_espacio:corazon_ciudad
item replace entity @a inventory.2 with voltaje_espacio:condensador_nubes
item replace entity @a inventory.3 with voltaje_espacio:vejiga
item replace entity @a inventory.4 with voltaje_espacio:alga_aerea
item replace entity @a inventory.5 with voltaje_espacio:drusa_bismuto
item replace entity @a inventory.6 with voltaje_espacio:mena_bismuto
item replace entity @a inventory.7 with voltaje_espacio:roca_venusiana
item replace entity @a inventory.8 with voltaje_espacio:roca_cuarteada
item replace entity @a inventory.9 with voltaje_espacio:casco_ciudad
item replace entity @a inventory.10 with voltaje_espacio:suelo_ciudad
item replace entity @a inventory.11 with voltaje_espacio:cristal_dorado
item replace entity @a inventory.12 with voltaje_espacio:luz_ciudad
item replace entity @a inventory.13 with voltaje_espacio:lona_globo
item replace entity @a inventory.14 with voltaje_espacio:azufre
item replace entity @a inventory.15 with voltaje_espacio:bloque_bismuto
item replace entity @a inventory.16 with voltaje_espacio:ladrillos_venusianos
item replace entity @a inventory.17 with voltaje_espacio:polvo_venusiano
item replace entity @a inventory.18 with voltaje_espacio:casco_espacial[voltaje_espacio:termico=true]
item replace entity @a inventory.19 with voltaje_espacio:mochila_espacial[voltaje_espacio:termico=true]
schedule function escena:e585a 4s
