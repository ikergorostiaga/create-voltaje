gamemode spectator @a
clear @a
effect clear @a
kill @e[tag=q]
summon voltaje:quimera 4.0 -60 108 {NoAI:1b,Tags:["q"],Cuerpo:"minecraft:horse",Gen:"minecraft:phantom",Montura:1b,Rotation:[180f,0f]}
summon voltaje:quimera 7.4 -60 108 {NoAI:1b,Tags:["q"],Cuerpo:"minecraft:wolf",Gen:"minecraft:creeper",Montura:0b,Rotation:[180f,0f]}
summon voltaje:quimera 10.8 -60 108 {NoAI:1b,Tags:["q"],Cuerpo:"minecraft:pig",Gen:"minecraft:blaze",Montura:0b,Rotation:[180f,0f]}
summon voltaje:quimera 14.2 -60 108 {NoAI:1b,Tags:["q"],Cuerpo:"minecraft:cow",Gen:"minecraft:enderman",Montura:0b,Rotation:[180f,0f]}
summon voltaje:quimera 17.6 -60 108 {NoAI:1b,Tags:["q"],Cuerpo:"minecraft:chicken",Gen:"minecraft:warden",Montura:0b,Rotation:[180f,0f]}
tp @a 10.8 -58.4 100.6 0 6
say ESCENA 375
schedule function escena:e376 14s
