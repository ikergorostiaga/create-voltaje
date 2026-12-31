ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
gamemode survival @a
tp @a -6.5 -60 -4.6 180 20
item replace entity @a hotbar.0 with voltaje_cocina:recetario
schedule function escena:e721a 4s
