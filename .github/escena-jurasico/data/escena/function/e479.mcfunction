kill @e[type=!player]
clear @a
effect clear @a
effect give @a regeneration infinite 4 true
time set 3000
summon voltaje_jurasico:braquiosaurio 12 -60 20 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[200f,0f]}
summon voltaje_jurasico:trex -8 -60 13 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[170f,0f]}
summon voltaje_jurasico:estegosaurio 3 -60 13 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[215f,0f]}
summon voltaje_jurasico:triceratops -15 -60 10 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[150f,0f]}
summon voltaje_jurasico:anquilosaurio 11 -60 9 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[205f,0f]}
summon voltaje_jurasico:raptor -3 -60 5 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[165f,0f]}
summon voltaje_jurasico:dilofosaurio 2 -60 5 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[190f,0f]}
summon voltaje_jurasico:pteranodon 6.5 -60 4.5 {Tags:["f"],PersistenceRequired:1b,NoAI:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[210f,0f]}
gamemode spectator @a
tp @a 0 -57.5 -9 facing 0 -58.2 8
say ESCENA 479
schedule function escena:e480 9s
