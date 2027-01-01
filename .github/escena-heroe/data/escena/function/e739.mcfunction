ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
execute as @a run voltaje_heroe traje @s nada
kill @e[tag=bicho]
kill @e[type=voltaje_heroe:centinela]
gamemode survival @a
time set 15000
tp @a 50.5 -60 34.5 0 2
execute as @a run voltaje_heroe traje @s clasico
summon husk 50.5 -60 45 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon husk 52.5 -60 46 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon husk 48.5 -60 46.5 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon husk 55.0 -60 50 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon husk 46.0 -60 50 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
schedule function escena:e739a 5s
