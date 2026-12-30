kill @e[type=!player]
clear @a
effect clear @a
effect give @a regeneration infinite 4 true
time set 3000
gamemode survival @a
summon voltaje_jurasico:estegosaurio 0.5 -60 5.5 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:72,Tono:1,Saciado:90,Rotation:[140f,0f]}
execute as @e[type=voltaje_jurasico:estegosaurio,limit=1] run voltaje_jurasico domar @s @a[limit=1]
tp @a 0.5 -60 1.8 0 15
say ESCENA 486
schedule function escena:e487 10s
