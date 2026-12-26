gamemode survival @a
clear @a
effect clear @a
tp @a 4 -60 105.5 180 20
item replace entity @a hotbar.0 with voltaje:laboratorio_genetico
item replace entity @a hotbar.1 with voltaje:barrera_laser
item replace entity @a hotbar.2 with voltaje:ojo_argos
say ESCENA 383
schedule function escena:fin 420s
