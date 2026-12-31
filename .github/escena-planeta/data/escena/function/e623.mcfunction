ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
execute as @a at @s run voltaje_planeta parar
weather clear
gamemode survival @a
tp @a 1 -60 8 facing 1 -60 20
item replace entity @a hotbar.0 with voltaje_planeta:estacion_alertas
item replace entity @a hotbar.1 with voltaje_planeta:sonda_tornados
item replace entity @a hotbar.2 with voltaje_planeta:estabilizador
item replace entity @a hotbar.3 with voltaje_planeta:generador_desastres
schedule function escena:e623a 4s
