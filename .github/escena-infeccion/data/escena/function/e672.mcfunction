ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode creative @a
tp @a 60 220 10 facing 60 221 20
item replace entity @a hotbar.0 with voltaje_infeccion:corazon_mutante
item replace entity @a hotbar.1 with voltaje_infeccion:microscopio
item replace entity @a hotbar.2 with voltaje_infeccion:difusor_cura
item replace entity @a hotbar.3 with voltaje_infeccion:cura_concentrada
schedule function escena:e672a 6s
