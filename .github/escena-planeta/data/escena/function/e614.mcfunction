ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
execute as @a at @s run voltaje_planeta parar
weather clear
gamemode survival @a
tp @a 150 -60 280 facing 160 -60 280
item replace entity @a hotbar.0 with voltaje_planeta:tornado_embotellado 4
summon husk 162 -60 278
summon husk 164 -60 280
summon husk 166 -60 282
summon husk 168 -60 284
schedule function escena:e614a 4s
