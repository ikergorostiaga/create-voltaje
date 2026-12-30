kill @e[type=!player]
clear @a
effect clear @a
effect give @a regeneration infinite 4 true
time set 3000
gamemode survival @a
summon voltaje_jurasico:trex 0.5 -60 10.5 {Tags:["f"],PersistenceRequired:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[120f,0f]}
summon voltaje_jurasico:raptor 5.5 -60 8.5 {Tags:["f"],PersistenceRequired:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[120f,0f],Sueno:6000}
item replace entity @a hotbar.0 with voltaje_jurasico:rifle_dardos[voltaje:energia=100000]
item replace entity @a hotbar.1 with voltaje_jurasico:dardo 32
tp @a 0.5 -60 -2.5 0 -8
schedule function escena:duerme 9s
say ESCENA 488
schedule function escena:fin 20s
