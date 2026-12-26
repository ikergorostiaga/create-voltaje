gamemode spectator @a
clear @a
effect clear @a
kill @e[tag=q]
summon voltaje:quimera 4.0 -60 108 {NoAI:1b,Tags:["q"],Cuerpo:"minecraft:cat",Gen:"minecraft:cave_spider",Montura:0b,Rotation:[180f,0f]}
summon voltaje:quimera 7.4 -60 108 {NoAI:1b,Tags:["q"],Cuerpo:"minecraft:sheep",Gen:"minecraft:snow_golem",Montura:0b,Rotation:[180f,0f]}
summon voltaje:quimera 10.8 -60 108 {NoAI:1b,Tags:["q"],Cuerpo:"minecraft:wolf",Gen:"minecraft:iron_golem",Montura:1b,Rotation:[180f,0f]}
summon voltaje:quimera 14.2 -60 108 {NoAI:1b,Tags:["q"],Cuerpo:"minecraft:fox",Gen:"minecraft:guardian",Montura:0b,Rotation:[180f,0f]}
summon voltaje:quimera 17.6 -60 108 {NoAI:1b,Tags:["q"],Cuerpo:"minecraft:spider",Gen:"minecraft:rabbit",Montura:0b,Rotation:[180f,0f]}
tp @a 10.8 -58.4 100.6 0 6
say ESCENA 376
schedule function escena:e377 14s
