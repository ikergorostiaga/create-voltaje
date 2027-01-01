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
execute as @a run voltaje_enjambre masa @s 400
execute as @a run voltaje_enjambre criatura @s minecraft:blaze ya
summon husk 78.5 -60 21 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon husk 78.8 -60 22.6 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon husk 78.2 -60 24.2 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
summon husk 78.6 -60 25.8 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
schedule function escena:e766a 4s
