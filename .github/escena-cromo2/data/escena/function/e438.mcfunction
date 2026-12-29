voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
voltaje_cromo poner @a[limit=1] columna_bateria legendario
voltaje_cromo poner @a[limit=1] cubierta_hackeo legendario
summon zombie 0.5 -60 10.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:60f,attributes:[{id:"minecraft:generic.max_health",base:60.0d}]}
summon zombie -2.5 -60 13.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:60f,attributes:[{id:"minecraft:generic.max_health",base:60.0d}]}
summon zombie 3.5 -60 13.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:60f,attributes:[{id:"minecraft:generic.max_health",base:60.0d}]}
summon husk 0.5 -60 15.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:60f,attributes:[{id:"minecraft:generic.max_health",base:60.0d}]}
effect give @e[type=!player] slowness 6 6 true
tp @a 0.5 -60 0.5 0 0
say ESCENA 438
schedule function escena:e439 30s
