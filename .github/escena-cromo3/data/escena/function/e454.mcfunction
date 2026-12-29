voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
time set 14200
summon voltaje_cromo:pandillero -3.2 -60 8.5 {PersistenceRequired:1b,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}],Team:"paz",Banda:0,Clase:0,Piel:0}
summon voltaje_cromo:pandillero -1.6 -60 8.5 {PersistenceRequired:1b,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}],Team:"paz",Banda:0,Clase:1,Piel:1}
summon voltaje_cromo:pandillero 0.0 -60 8.5 {PersistenceRequired:1b,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}],Team:"paz",Banda:0,Clase:2,Piel:2}
summon voltaje_cromo:pandillero 1.6 -60 8.5 {PersistenceRequired:1b,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}],Team:"paz",Banda:1,Clase:0,Piel:0}
summon voltaje_cromo:pandillero 3.2 -60 8.5 {PersistenceRequired:1b,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}],Team:"paz",Banda:1,Clase:1,Piel:1}
summon voltaje_cromo:pandillero 4.8 -60 8.5 {PersistenceRequired:1b,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}],Team:"paz",Banda:1,Clase:2,Piel:2}
gamemode spectator @a
tp @a 0.8 -60 3.2 facing 0.8 -60.52 8.5
say ESCENA 454
schedule function escena:e455 9s
