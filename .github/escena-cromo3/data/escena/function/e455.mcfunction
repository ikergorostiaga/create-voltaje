voltaje_cromo ritmo 20
kill @e[type=!player]
summon voltaje_cromo:jefe_banda -2.6 -60 8.5 {PersistenceRequired:1b,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}],Team:"paz",Banda:0,Clase:2}
summon voltaje_cromo:jefe_banda 0 -60 8.5 {PersistenceRequired:1b,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}],Team:"paz",Banda:1,Clase:2}
summon voltaje_cromo:cirujano 2.2 -60 8.5 {PersistenceRequired:1b,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}],Team:"paz"}
summon voltaje_cromo:pandillero 4.0 -60 8.5 {PersistenceRequired:1b,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}],Team:"paz",Banda:2,Clase:2}
gamemode spectator @a
tp @a 0.7 -60 3.8 facing 0.7 -60.52 8.5
say ESCENA 455
schedule function escena:e456 9s
