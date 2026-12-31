ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
execute in minecraft:overworld run tp @a 0.5 -60 0.5 0 0
item replace entity @a hotbar.0 with voltaje_cromo:sillon_inmersion
schedule function escena:e572a 4s
