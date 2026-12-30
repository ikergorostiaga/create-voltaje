kill @e[type=!player]
time set 3000
summon voltaje_jurasico:raptor -6 -60 6 {Tags:["f"],PersistenceRequired:1b,Crecido:100,Tono:0,Saciado:10,Rotation:[-90f,0f]}
summon voltaje_jurasico:raptor -7 -60 9 {Tags:["f"],PersistenceRequired:1b,Crecido:100,Tono:1,Saciado:10,Rotation:[-90f,0f]}
summon cow 6 -60 8 {PersistenceRequired:1b}
summon cow 8 -60 6 {PersistenceRequired:1b}
gamemode spectator @a
tp @a 1 -57.5 -2 facing 1 -60 8
say ESCENA 487
schedule function escena:e488 13s
