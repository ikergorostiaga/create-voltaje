voltaje_cromo ritmo 6
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
voltaje_cromo poner @a[limit=1] columna_bateria legendario
voltaje_cromo poner @a[limit=1] brazos_gorila legendario
summon husk 0.5 -60 5.0 {PersistenceRequired:1b,Rotation:[180f,0f],Health:100f,attributes:[{id:"minecraft:generic.max_health",base:100.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk -1.5 -60 13.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk 0.5 -60 14.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk 2.5 -60 13.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
tp @a 0.5 -60 2.5 0 5
say ESCENA 429
schedule function escena:e430 9s
