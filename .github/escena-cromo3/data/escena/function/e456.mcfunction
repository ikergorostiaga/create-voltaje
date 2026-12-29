voltaje_cromo ritmo 20
kill @e[type=!player]
summon voltaje_cromo:ciberpsicopata -2.4 -60 8.5 {PersistenceRequired:1b,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}],Team:"paz",Piel:0}
summon voltaje_cromo:ciberpsicopata 0.20000000000000018 -60 8.5 {PersistenceRequired:1b,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}],Team:"paz",Piel:1}
summon voltaje_cromo:ciberpsicopata 2.8000000000000003 -60 8.5 {PersistenceRequired:1b,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}],Team:"paz",Piel:2}
gamemode spectator @a
tp @a 0.2 -60 4.0 facing 0.2 -60.52 8.5
say ESCENA 456
schedule function escena:e457 9s
