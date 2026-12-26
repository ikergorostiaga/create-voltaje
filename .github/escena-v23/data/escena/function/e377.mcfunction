gamemode survival @a
clear @a
effect clear @a
kill @e[tag=q]
summon voltaje:quimera 10 -60 104 {Tags:["q"],Cuerpo:"minecraft:horse",Gen:"minecraft:phantom",Montura:1b,Rotation:[180f,0f]}
tp @a 10 -60 101 0 0
schedule function escena:e377b 1s
say ESCENA 377
schedule function escena:e378 24s
