voltaje_cromo ritmo 6
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
gamemode survival @a
voltaje_cromo poner @a[limit=1] columna_bateria legendario
voltaje_cromo poner @a[limit=1] brazos_gorila legendario
item replace entity @a hotbar.0 with voltaje_cromo:katana_neon
summon husk 0.5 -60 6.0 {PersistenceRequired:1b,Rotation:[180f,0f],Health:60f,attributes:[{id:"minecraft:generic.max_health",base:60.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk 0.9 -60 8.0 {PersistenceRequired:1b,Rotation:[180f,0f],Health:60f,attributes:[{id:"minecraft:generic.max_health",base:60.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
summon husk 0.1 -60 9.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:60f,attributes:[{id:"minecraft:generic.max_health",base:60.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
tp @a 0.5 -60 1.5 0 0
say ESCENA 458
schedule function escena:e459 9s
