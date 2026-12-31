ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a saturation infinite 0 true
gamemode survival @a
time set 4000
summon voltaje_feria:bolido 8.5 -60 3.5 {Color:14,Dorsal:7,Mejoras:8,Energia:350000,Rotation:[90f,0f],Tags:["yo"]}
tp @a 8.5 -60 5 90 8
schedule function escena:e702_0 14s
schedule function escena:e702a 18s
