voltaje_cromo ritmo 6
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
voltaje_cromo poner @a[limit=1] columna_bateria legendario
voltaje_cromo poner @a[limit=1] latigo_energia legendario
summon husk 0.5 -60 17.5 {PersistenceRequired:1b,Rotation:[180f,0f],Health:200f,attributes:[{id:"minecraft:generic.max_health",base:200.0d}],NoGravity:0b}
tp @a 0.5 -60 1.5 0 0
say ESCENA 432
schedule function escena:e433 5s
