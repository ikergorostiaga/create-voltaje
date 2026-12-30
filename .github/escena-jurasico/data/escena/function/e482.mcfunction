kill @e[type=!player]
summon voltaje_jurasico:mosasaurio 75 -57 12 {Tags:["f"],PersistenceRequired:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[110f,0f]}
summon voltaje_jurasico:mosasaurio 70 -56 14 {Tags:["f"],PersistenceRequired:1b,Crecido:25,Tono:0,Saciado:90,Rotation:[60f,0f]}
gamemode spectator @a
tp @a 66 -57 6 facing 75 -57 13
say ESCENA 482
schedule function escena:e483 14s
