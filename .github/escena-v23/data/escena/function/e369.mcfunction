gamemode creative @a
clear @a
effect clear @a
kill @e[type=voltaje:argos]
kill @e[tag=golem]
kill @e[type=voltaje:rodador,x=100,y=-60,z=18,dx=32,dy=30,dz=32]
summon zombie 116 -57 42 {NoAI:1b,Tags:["golem"],Health:900f,attributes:[{id:"minecraft:generic.max_health",base:900}]}
summon zombie 118 -57 43 {NoAI:1b,Tags:["golem"],Health:900f,attributes:[{id:"minecraft:generic.max_health",base:900}]}
tp @a 113.5 -57 33 facing 116 -56.4 42
item replace entity @a hotbar.0 with voltaje:ojo_argos[voltaje:energia=400000]
item replace entity @a hotbar.1 with voltaje:nucleo_argos
item replace entity @a hotbar.2 with voltaje:tarjeta_amarilla
item replace entity @a hotbar.3 with voltaje:tarjeta_roja
item replace entity @a hotbar.4 with voltaje:barrera_laser
item replace entity @a hotbar.5 with voltaje:valvula_refrigerante
item replace entity @a hotbar.6 with voltaje:luz_emergencia
item replace entity @a hotbar.7 with voltaje:consola_central
item replace entity @a hotbar.8 with voltaje:bidon_residuos
say ESCENA 369
schedule function escena:fin 30s
