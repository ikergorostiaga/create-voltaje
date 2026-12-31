ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
execute in overworld run tp @a 4 -60 4 facing 4 -59 30
item replace entity @a hotbar.0 with voltaje_planeta:tuneladora
item replace entity @a hotbar.1 with voltaje_planeta:guante_tierra
item replace entity @a hotbar.2 with voltaje_planeta:broca_carbonado
item replace entity @a hotbar.3 with voltaje_planeta:carbonado
item replace entity @a hotbar.4 with voltaje_planeta:rubi
item replace entity @a hotbar.5 with voltaje_planeta:aguijon_cristal
item replace entity @a hotbar.6 with voltaje_planeta:capullo_cristal
item replace entity @a hotbar.7 with voltaje_planeta:cristal_rosa
item replace entity @a hotbar.8 with voltaje_planeta:flor_farol
item replace entity @a inventory.0 with voltaje_planeta:topo_minero_spawn_egg
item replace entity @a inventory.1 with voltaje_planeta:geodon_spawn_egg
item replace entity @a inventory.2 with voltaje_planeta:escorpion_cristal_spawn_egg
item replace entity @a inventory.3 with voltaje_planeta:brote_azul
item replace entity @a inventory.4 with voltaje_planeta:liana_luz
item replace entity @a inventory.5 with voltaje_planeta:hierba_luz
item replace entity @a inventory.6 with voltaje_planeta:musgo_luz
item replace entity @a inventory.7 with voltaje_planeta:mena_rubi
item replace entity @a inventory.8 with voltaje_planeta:mena_carbonado
schedule function escena:e641a 3s
