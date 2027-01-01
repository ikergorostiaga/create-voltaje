kill @e[tag=bicho]
tp @a 78.5 -60 16.5 0 10
execute as @a run voltaje_enjambre masa @s 150
execute as @a run voltaje_enjambre reserva @s 120
summon husk 80.3 -60 17.5 {Tags:["bicho"],NoAI:1b,Rotation:[180f,0f]}
