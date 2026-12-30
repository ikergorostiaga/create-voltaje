kill @e[type=!player]
summon voltaje_jurasico:triceratops -5 -60 7 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[150f,0f]}
summon voltaje_jurasico:estegosaurio 1.5 -60 8 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[120f,0f]}
summon voltaje_jurasico:anquilosaurio 6.5 -60 6 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[220f,0f]}
gamemode spectator @a
tp @a 0.5 -58.8 -1 facing 0.5 -59.4 8
say ESCENA 481
schedule function escena:e482 9s
