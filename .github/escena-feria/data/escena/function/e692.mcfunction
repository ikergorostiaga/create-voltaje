ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a saturation infinite 0 true
gamemode survival @a
tp @a 14 -60 -52 facing 14 -59 -20
item replace entity @a hotbar.0 with voltaje_feria:tramo_via 64
item replace entity @a hotbar.1 with voltaje_feria:coche_choque
item replace entity @a hotbar.2 with voltaje_feria:algodon_azucar
item replace entity @a hotbar.3 with voltaje_feria:globo
item replace entity @a hotbar.4 with voltaje_feria:peluche_creeper
item replace entity @a hotbar.5 with voltaje_feria:peluche_dino
item replace entity @a hotbar.6 with voltaje_feria:poste_luces 16
item replace entity @a hotbar.7 with voltaje_feria:estacion_montana
item replace entity @a hotbar.8 with voltaje_feria:martillo_feria
item replace entity @a inventory.0 with voltaje_feria:noria
item replace entity @a inventory.1 with voltaje_feria:cabina_choque
item replace entity @a inventory.2 with voltaje_feria:taquilla
item replace entity @a inventory.3 with voltaje_feria:puesto_algodon
item replace entity @a inventory.4 with voltaje_feria:pista_choque 64
item replace entity @a inventory.5 with voltaje_feria:peluche_vaca
item replace entity @a inventory.6 with voltaje_feria:peluche_pato
item replace entity @a inventory.7 with voltaje_feria:globo[voltaje_feria:color=4]
item replace entity @a inventory.8 with voltaje_feria:globo[voltaje_feria:color=5]
item replace entity @a inventory.9 with voltaje_feria:globo[voltaje_feria:color=11]
item replace entity @a inventory.10 with voltaje_feria:globo[voltaje_feria:color=10]
item replace entity @a inventory.11 with voltaje_feria:globo[voltaje_feria:color=1]
item replace entity @a inventory.12 with voltaje_feria:coche_choque[voltaje_feria:color=4]
item replace entity @a inventory.13 with voltaje_feria:coche_choque[voltaje_feria:color=11]
item replace entity @a inventory.14 with voltaje_feria:coche_choque[voltaje_feria:color=5]
item replace entity @a inventory.15 with voltaje_feria:algodon_azucar[voltaje_feria:color=1]
item replace entity @a inventory.16 with voltaje_feria:algodon_azucar[voltaje_feria:color=2]
item replace entity @a inventory.17 with voltaje_feria:algodon_azucar[voltaje_feria:color=3]
schedule function escena:e692a 3s
