kill @e[type=!player]
summon voltaje_jurasico:trex -56.5 -60 12.5 {Tags:["f"],PersistenceRequired:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[-120f,0f]}
summon voltaje_jurasico:triceratops -48 -60 12 {Tags:["f"],PersistenceRequired:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[120f,0f]}
gamemode spectator @a
tp @a -54 -58 1.5 facing -54 -58 12
say ESCENA 495
schedule function escena:e496 13s
