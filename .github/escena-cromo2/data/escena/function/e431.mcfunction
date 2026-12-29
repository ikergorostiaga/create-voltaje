voltaje_cromo ritmo 5
fill -3 -60 5 4 -57 6 air
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
voltaje_cromo poner @a[limit=1] columna_bateria legendario
voltaje_cromo poner @a[limit=1] latigo_energia legendario
summon husk -3.0 -60 7.0 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk -1.0 -60 8.0 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk 1.5 -60 8.0 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk 3.5 -60 7.0 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
tp @a 0.5 -60 2.5 0 2
say ESCENA 431
schedule function escena:e432 8s
