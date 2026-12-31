ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a saturation infinite 0 true
gamemode survival @a
tp @a 14 -60 -52 facing 14 -59 -60
item replace entity @a hotbar.0 with voltaje_feria:estacion_montana
item replace entity @a hotbar.1 with voltaje_feria:noria
item replace entity @a hotbar.2 with voltaje_feria:cabina_choque
item replace entity @a hotbar.3 with voltaje_feria:taquilla
schedule function escena:e695a 6s
