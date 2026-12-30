kill @e[type=!player]
summon voltaje_jurasico:trex -4 -60 9 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[165f,0f]}
summon voltaje_jurasico:raptor 1.5 -60 6 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[190f,0f]}
summon voltaje_jurasico:dilofosaurio 4.5 -60 6 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[200f,0f]}
gamemode spectator @a
tp @a 0 -59.2 -0.5 facing 0 -58 8
schedule function escena:ruge 3s
say ESCENA 480
schedule function escena:e481 10s
