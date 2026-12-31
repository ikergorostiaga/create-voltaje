ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode spectator @a
summon voltaje_infeccion:infectado -9 220 0 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f],Variante:0}
summon voltaje_infeccion:infectado -7 220 0 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f],Variante:1}
summon voltaje_infeccion:infectado -5 220 0 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f],Variante:2}
summon voltaje_infeccion:infectado -3 220 0 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f],Variante:3}
summon voltaje_infeccion:bestia 0.0 220 0 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f],Variante:0}
summon voltaje_infeccion:bestia 2.4 220 0 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f],Variante:1}
summon voltaje_infeccion:bestia 4.8 220 0 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f],Variante:2}
summon voltaje_infeccion:bestia 7.199999999999999 220 0 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f],Variante:3}
summon voltaje_infeccion:trepador 10 220 0 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}
summon voltaje_infeccion:hinchado 13 220 0 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}
tp @a 2 224 12 facing 2 220.5 0
schedule function escena:e655a 22s
