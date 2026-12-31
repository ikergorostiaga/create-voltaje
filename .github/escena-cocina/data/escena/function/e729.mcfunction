ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
gamemode survival @a
time set 15000
kill @e[tag=bicho]
tp @a 50.5 -60 30.5 0 5
summon zombie 50.5 -60 32.8 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f],Health:20f}
summon zombie 52.1 -60 34.5 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f],Health:20f}
summon zombie 48.7 -60 35 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f],Health:20f}
summon zombie 50.7 -60 37 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f],Health:20f}
schedule function escena:e729a 5s
