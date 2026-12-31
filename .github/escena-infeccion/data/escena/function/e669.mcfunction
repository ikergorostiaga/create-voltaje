ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode survival @a
kill @e[type=!player]
tp @a 50 220 14 facing 58 221 14
item replace entity @a hotbar.0 with voltaje_infeccion:brazo_mutante
summon minecraft:zombie 60 220 14 {NoAI:0b,Tags:["foto"]}
summon minecraft:pig 52 220 12
summon minecraft:pig 53 220 16
summon minecraft:pig 49 220 17
schedule function escena:e669a 2s
