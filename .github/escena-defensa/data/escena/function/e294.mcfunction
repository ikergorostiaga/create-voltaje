execute if entity @e[tag=orb6,nbt={Health:1000f},x=140,y=-60,z=-281,distance=..2] run say FALLO el fusil de plasma hiere
execute unless entity @e[tag=orb6,nbt={Health:1000f},x=140,y=-60,z=-281,distance=..2] run say OK el fusil de plasma hiere
kill @e[tag=orb6]
time set 5000
clear @a
item replace entity @a hotbar.0 with voltaje_defensa:transmisor
item replace entity @a hotbar.1 with voltaje_defensa:fusil_plasma[voltaje:energia=40000]
item replace entity @a hotbar.2 with voltaje_defensa:platillo[voltaje:energia=900000]
item replace entity @a hotbar.3 with voltaje_defensa:aleacion_alienigena
item replace entity @a hotbar.4 with voltaje_defensa:nucleo_plasma
item replace entity @a hotbar.5 with voltaje_defensa:cerebro_nodriza
item replace entity @a hotbar.6 with voltaje_defensa:marciano_spawn_egg
item replace entity @a hotbar.7 with voltaje_defensa:ovni_spawn_egg
item replace entity @a hotbar.8 with voltaje_defensa:nave_nodriza_spawn_egg
say ESCENA 294
