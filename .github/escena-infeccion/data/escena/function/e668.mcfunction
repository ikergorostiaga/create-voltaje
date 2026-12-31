ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode survival @a
tp @a 50 220 14 facing 58 220.6 14
item replace entity @a hotbar.0 with voltaje_infeccion:pulverizador_cura[voltaje:energia=100000]
item replace entity @a hotbar.1 with voltaje_infeccion:granada_cura 8
item replace entity @a hotbar.2 with voltaje_infeccion:cura 8
summon voltaje_infeccion:infectado 57 220 12 {NoAI:1b,PersistenceRequired:1b,Rotation:[90f,0f],Variante:0}
summon voltaje_infeccion:infectado 58 220 14 {NoAI:1b,PersistenceRequired:1b,Rotation:[90f,0f],Variante:1}
summon voltaje_infeccion:infectado 59 220 16 {NoAI:1b,PersistenceRequired:1b,Rotation:[90f,0f],Variante:2}
schedule function escena:e668a 3s
