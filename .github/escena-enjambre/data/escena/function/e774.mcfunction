ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s nuevo
execute as @a run voltaje_enjambre ser @s alien ya
time set 4000
kill @e[type=voltaje_enjambre:reina]
kill @e[type=voltaje_enjambre:rival]
tp @a 78.5 -60 16.5 0 -4
execute as @a run voltaje_enjambre habilidad @s todas 9
execute as @a run voltaje_enjambre masa @s 400
summon voltaje_enjambre:reina 78.5 -60 23 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon voltaje_enjambre:rival 75.1 -60 20.5 {Tags:["bicho"],NoAI:1b,Rotation:[139.2f,0f]}
summon voltaje_enjambre:rival 81.9 -60 20.5 {Tags:["bicho"],NoAI:1b,Rotation:[220.8f,0f]}
schedule function escena:e774a 4s
