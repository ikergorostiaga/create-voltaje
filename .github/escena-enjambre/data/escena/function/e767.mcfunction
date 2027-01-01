ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s nuevo
execute as @a run voltaje_enjambre ser @s alien ya
time set 12700
tp @a 78.5 -60 16.5 0 4
execute as @a run voltaje_enjambre habilidad @s todas 9
execute as @a run voltaje_enjambre masa @s 200
execute as @a run voltaje_enjambre orden @s 6 3
summon husk 78.5 -60 26 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon husk 82.5 -60 28 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon husk 74.5 -60 29 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
schedule function escena:e767a 4s
