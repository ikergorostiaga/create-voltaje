ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a saturation infinite 0 true
gamemode survival @a
tp @a -14 -60 3 facing 0 -59 5
item replace entity @a hotbar.0 with voltaje_feria:bolido
item replace entity @a hotbar.1 with voltaje_feria:torre_meta
item replace entity @a hotbar.2 with voltaje_feria:taller_carreras
item replace entity @a hotbar.3 with voltaje_feria:asfalto 64
item replace entity @a hotbar.4 with voltaje_feria:piano 64
item replace entity @a hotbar.5 with voltaje_feria:barrera_neumaticos 16
item replace entity @a hotbar.6 with voltaje_feria:valla_anuncios 16
item replace entity @a hotbar.7 with voltaje_feria:copa_oro
item replace entity @a hotbar.8 with voltaje_feria:copa_plata
item replace entity @a inventory.0 with voltaje_feria:linea_meta 64
item replace entity @a inventory.1 with voltaje_feria:asfalto_parrilla 64
item replace entity @a inventory.2 with voltaje_feria:copa_bronce
item replace entity @a inventory.3 with voltaje_feria:bolido[voltaje_feria:color=4]
item replace entity @a inventory.4 with voltaje_feria:bolido[voltaje_feria:color=11]
item replace entity @a inventory.5 with voltaje_feria:bolido[voltaje_feria:color=5]
item replace entity @a inventory.6 with voltaje_feria:bolido[voltaje_feria:color=0]
item replace entity @a inventory.7 with voltaje_feria:bolido[voltaje_feria:color=15]
item replace entity @a inventory.8 with voltaje_feria:bolido[voltaje_feria:color=10]
schedule function escena:e708a 3s
