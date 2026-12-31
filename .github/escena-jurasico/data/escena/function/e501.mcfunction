kill @e[type=!player]
clear @a
effect clear @a
effect give @a regeneration infinite 4 true
effect give @a water_breathing infinite 0 true
time set 3000
gamemode survival @a
tp @a 0.5 -60 0.5 0 5
summon voltaje_jurasico:trex 0.5 -60 0.5 {Tags:["f"],PersistenceRequired:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[0f,0f],Silla:1b}
execute as @e[tag=f,limit=1] run voltaje_jurasico domar @s @a[limit=1]
execute as @a run ride @s mount @e[tag=f,limit=1]
say ESCENA 501
schedule function escena:e502 9s
