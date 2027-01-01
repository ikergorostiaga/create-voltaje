ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s nuevo
execute as @a run voltaje_enjambre ser @s alien ya
time set 4000
kill @e[type=voltaje_enjambre:cria]
tp @a 78.5 -60 16.5 0 4
execute as @a run voltaje_enjambre habilidad @s todas 9
execute as @a run voltaje_enjambre masa @s 400
execute as @a run voltaje_enjambre atencion @s 64
summon voltaje_enjambre:cazador 76.3 -60 20.5 {Tags:["bicho"],NoAI:1b,PersistenceRequired:1b,Tipo:0,Rotation:[205f,0f]}
summon voltaje_enjambre:cazador 78.5 -60 20.2 {Tags:["bicho"],NoAI:1b,PersistenceRequired:1b,Tipo:1,Rotation:[180f,0f]}
summon voltaje_enjambre:cazador 80.7 -60 20.5 {Tags:["bicho"],NoAI:1b,PersistenceRequired:1b,Tipo:2,Rotation:[155f,0f]}
schedule function escena:e771a 4s
