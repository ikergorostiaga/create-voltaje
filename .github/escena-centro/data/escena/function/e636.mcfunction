ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
kill @e[tag=t]
execute in overworld run tp @a 4.5 -60 20.5 -90 76
execute in overworld run summon voltaje_planeta:tuneladora 8.5 -60 20.5 {Energia:2000000,Carbonado:0b,Rotation:[-90f,0f],Tags:["t"]}
schedule function escena:e636b 2s
schedule function escena:e636a 5s
