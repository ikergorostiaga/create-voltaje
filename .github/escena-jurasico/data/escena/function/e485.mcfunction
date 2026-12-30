kill @e[type=!player]
clear @a
effect clear @a
effect give @a regeneration infinite 4 true
time set 3000
gamemode survival @a
summon voltaje_jurasico:pteranodon -40.5 -60 30.5 {Tags:["f"],PersistenceRequired:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[-90f,0f],Silla:1b}
execute as @e[type=voltaje_jurasico:pteranodon,limit=1] run voltaje_jurasico domar @s @a[limit=1]
execute as @a run ride @s mount @e[type=voltaje_jurasico:pteranodon,limit=1]
say ESCENA 485
schedule function escena:e486 26s
