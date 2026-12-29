voltaje_cromo ritmo 8
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
voltaje_cromo poner @a[limit=1] columna_bateria legendario
voltaje_cromo poner @a[limit=1] lanzamisiles legendario
summon husk -5.5 -60 17.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk -3.0 -60 19.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk -0.5 -60 18.0 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk 2.0 -60 20.0 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk 4.5 -60 18.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk 6.5 -60 17.0 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
tp @a 0.5 -60 -4.5 0 -2
say ESCENA 433
schedule function escena:e434 10s
