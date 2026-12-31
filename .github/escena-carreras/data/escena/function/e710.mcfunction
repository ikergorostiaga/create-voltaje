ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a saturation infinite 0 true
gamemode survival @a
tp @a -14 -60 3 facing 0 -59 5
item replace entity @a hotbar.0 with voltaje_feria:torre_meta
item replace entity @a hotbar.1 with voltaje_feria:taller_carreras
schedule function escena:e710a 3s
