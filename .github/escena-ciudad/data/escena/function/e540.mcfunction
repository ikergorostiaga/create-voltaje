voltaje_cromo ciudad estrellas @a[limit=1] 0
ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
gamemode spectator @a
time set 6000
execute in minecraft:overworld run summon voltaje_cromo:aerocoche -5 -59.8 40 {Tags:["pose"],Modelo:0,Color:14,Energia:900000,Rotation:[150f,0f]}
execute in minecraft:overworld run summon voltaje_cromo:aerocoche 0 -59.8 40 {Tags:["pose"],Modelo:1,Color:3,Energia:900000,Rotation:[150f,0f]}
execute in minecraft:overworld run summon voltaje_cromo:aerocoche 5.5 -59.8 40 {Tags:["pose"],Modelo:2,Color:1,Energia:900000,Rotation:[150f,0f]}
execute in minecraft:overworld run tp @a 0.5 -58.2 32.5 0 12
schedule function escena:e540p 7s
