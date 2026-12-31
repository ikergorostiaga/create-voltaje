ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
execute in overworld run tp @a 4 -60 4 facing 4 -59.6 30
item replace entity @a hotbar.0 with voltaje_planeta:guante_tierra[voltaje:energia=300000]
summon husk 4 -60 10 {NoAI:1b}
summon husk 5 -60 12 {NoAI:1b}
summon husk 4 -60 14 {NoAI:1b}
summon husk 5 -60 16 {NoAI:1b}
schedule function escena:e642a 4s
