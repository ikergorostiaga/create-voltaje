voltaje_cromo ritmo 6
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
voltaje_cromo poner @a[limit=1] columna_bateria legendario
voltaje_cromo poner @a[limit=1] cuchillas_mantis legendario
summon husk 0.5 -60 13.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d},{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.attack_damage",base:0.0d}]}
tp @a 0.5 -60 4.5 0 0
say ESCENA 428
schedule function escena:e429 6s
