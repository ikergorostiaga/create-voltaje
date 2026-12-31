ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
gamemode survival @a
time set 15000
kill @e[tag=bicho]
tp @a 50.5 -60 30.5 0 5
summon zombie 50.5 -60 40 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon creeper 55.5 -60 42 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon skeleton 45.5 -60 44 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
schedule function escena:e730a 5s
