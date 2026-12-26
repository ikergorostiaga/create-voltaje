gamemode survival @a
clear @a
effect clear @a
kill @e[tag=q]
summon voltaje:quimera 10 -60 104 {Tags:["q"],Cuerpo:"minecraft:wolf",Gen:"minecraft:blaze",Montura:1b,Rotation:[180f,0f]}
tp @a 10 -60 101 0 0
summon husk 10.5 -60 111 {NoAI:1b,Tags:["q2"]}
schedule function escena:e377b 1s
say ESCENA 378
schedule function escena:fin 24s
