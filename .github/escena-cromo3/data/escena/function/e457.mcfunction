voltaje_cromo ritmo 10
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
gamemode survival @a
item replace entity @a hotbar.0 with voltaje_cromo:pistola_inteligente[voltaje:energia=60000]
summon husk -3.5 -60 14.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:60f,attributes:[{id:"minecraft:generic.max_health",base:60.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk 0.5 -60 16.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:60f,attributes:[{id:"minecraft:generic.max_health",base:60.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk 4.5 -60 14.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:60f,attributes:[{id:"minecraft:generic.max_health",base:60.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
tp @a 0.5 -60 1.5 0 0
say ESCENA 457
schedule function escena:e458 14s
