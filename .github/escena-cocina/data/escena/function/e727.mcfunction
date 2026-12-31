ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
gamemode survival @a
time set 15000
kill @e[tag=bicho]
tp @a 50.5 -60 30.5 0 5
summon zombie 48.5 -60 36.5 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon zombie 50.5 -60 36.5 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon zombie 52.5 -60 36.5 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
schedule function escena:e727a 5s
