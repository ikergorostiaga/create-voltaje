ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode survival @a
tp @a 40 220 10 facing 40 221 23
item replace entity @a hotbar.0 with voltaje_infeccion:kit_muestras
item replace entity @a hotbar.1 with voltaje_infeccion:formula_cura
item replace entity @a hotbar.2 with voltaje_infeccion:antiviral
item replace entity @a hotbar.3 with voltaje_infeccion:cura
item replace entity @a hotbar.4 with voltaje_infeccion:vacuna
item replace entity @a hotbar.5 with voltaje_infeccion:cura_concentrada
item replace entity @a hotbar.6 with voltaje_infeccion:granada_cura
item replace entity @a hotbar.7 with voltaje_infeccion:pulverizador_cura[voltaje:energia=100000]
item replace entity @a hotbar.8 with voltaje_infeccion:escaner_biologico[voltaje:energia=100000]
item replace entity @a inventory.0 with voltaje_infeccion:microscopio
item replace entity @a inventory.1 with voltaje_infeccion:centrifugadora
item replace entity @a inventory.2 with voltaje_infeccion:biorreactor
item replace entity @a inventory.3 with voltaje_infeccion:difusor_cura
item replace entity @a inventory.4 with voltaje_infeccion:arco_descontaminacion
item replace entity @a inventory.5 with voltaje_infeccion:mascara_gas
item replace entity @a inventory.6 with voltaje_infeccion:brazo_mutante
item replace entity @a inventory.7 with voltaje_infeccion:vial_mutante
item replace entity @a inventory.8 with voltaje_infeccion:corazon_cero
item replace entity @a inventory.9 with voltaje_infeccion:masa_mutante
item replace entity @a inventory.10 with voltaje_infeccion:bola_esporas
item replace entity @a inventory.11 with voltaje_infeccion:tejido_infectado
item replace entity @a inventory.12 with voltaje_infeccion:anticuerpos
item replace entity @a inventory.13 with voltaje_infeccion:pared_laboratorio
item replace entity @a inventory.14 with voltaje_infeccion:luz_laboratorio
item replace entity @a inventory.15 with voltaje_infeccion:consola_contencion
item replace entity @a inventory.16 with voltaje_infeccion:corazon_mutante
item replace entity @a inventory.17 with voltaje_infeccion:cartel_biologico
item replace entity @a inventory.18 with voltaje_infeccion:pantalla_laboratorio
item replace entity @a inventory.19 with voltaje_infeccion:biomasa
item replace entity @a inventory.20 with voltaje_infeccion:pustula
item replace entity @a inventory.21 with voltaje_infeccion:saco
item replace entity @a inventory.22 with voltaje_infeccion:tentaculo
item replace entity @a inventory.23 with voltaje_infeccion:venas
item replace entity @a inventory.24 with voltaje_infeccion:membrana
item replace entity @a inventory.25 with voltaje_infeccion:madera_infectada
item replace entity @a inventory.26 with voltaje_infeccion:cristal_contencion
schedule function escena:e667a 3s
