ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
kill @e[tag=t]
execute in overworld run tp @a 13.5 -60 14.5 -90 4
execute in overworld run summon voltaje_planeta:tuneladora 15.5 -60 14.5 {Energia:2000000,Carbonado:1b,Rotation:[-90f,0f],Tags:["t"]}
schedule function escena:e637b 2s
schedule function escena:e637a 5s
