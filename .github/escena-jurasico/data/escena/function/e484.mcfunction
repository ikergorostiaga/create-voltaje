kill @e[type=!player]
clear @a
effect clear @a
effect give @a regeneration infinite 4 true
time set 3000
gamemode survival @a
summon voltaje_jurasico:trex 0.5 -60 0.5 {Tags:["f"],PersistenceRequired:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[0f,0f],Silla:1b}
execute as @e[type=voltaje_jurasico:trex,limit=1] run voltaje_jurasico domar @s @a[limit=1]
summon cow -1 -60 8 {PersistenceRequired:1b}
summon cow 2 -60 9 {PersistenceRequired:1b}
summon cow 0 -60 11 {PersistenceRequired:1b}
execute as @a run ride @s mount @e[type=voltaje_jurasico:trex,limit=1]
say ESCENA 484
schedule function escena:e485 26s
