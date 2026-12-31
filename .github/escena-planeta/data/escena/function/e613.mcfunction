ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
execute as @a at @s run voltaje_planeta parar
weather clear
gamemode survival @a
tp @a 150 -60 160 facing 150 -60.5 163
item replace entity @a hotbar.0 with voltaje_planeta:sonda_tornados 2
schedule function escena:e613a 4s
