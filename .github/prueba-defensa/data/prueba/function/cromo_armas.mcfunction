# Voltaje: Cromo 0.2: las armas de los brazos
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -20 -60 -8 80 -56 40 air
execute store result score cr prueba run voltaje_cromo probar
execute if score cr prueba matches 0 run say OK un jugador pega con las cuchillas y el látigo, rompe piedra a puñetazos y pierde la cabeza con demasiado cromo
execute unless score cr prueba matches 0 run say FALLO un jugador pega con las cuchillas y el látigo, rompe piedra a puñetazos y pierde la cabeza con demasiado cromo
summon voltaje_cromo:voluntario -14.5 -60 0.5 {Tags:["d1"],PersistenceRequired:1b,NoAI:1b,Rotation:[0f,0f]}
voltaje_cromo poner @e[tag=d1,limit=1] latigo_energia legendario
summon minecraft:husk -16.5 -60 4.5 {Tags:["d1a"],PersistenceRequired:1b,NoAI:1b}
summon minecraft:husk -14.5 -60 6.5 {Tags:["d1b"],PersistenceRequired:1b,NoAI:1b}
summon minecraft:husk -12.5 -60 4.5 {Tags:["d1c"],PersistenceRequired:1b,NoAI:1b}
summon minecraft:husk -14.5 -60 -3.5 {Tags:["d1d"],PersistenceRequired:1b,NoAI:1b}
voltaje_cromo usar @e[tag=d1,limit=1] aire
execute unless entity @e[tag=d1a,nbt={Health:20.0f}] run say OK el látigo alcanza al de la izquierda
execute if entity @e[tag=d1a,nbt={Health:20.0f}] run say FALLO el látigo alcanza al de la izquierda
execute unless entity @e[tag=d1b,nbt={Health:20.0f}] run say OK el látigo alcanza al del centro
execute if entity @e[tag=d1b,nbt={Health:20.0f}] run say FALLO el látigo alcanza al del centro
execute unless entity @e[tag=d1c,nbt={Health:20.0f}] run say OK el látigo alcanza al de la derecha
execute if entity @e[tag=d1c,nbt={Health:20.0f}] run say FALLO el látigo alcanza al de la derecha
execute if entity @e[tag=d1d,nbt={Health:20.0f}] run say OK y no al de detrás
execute unless entity @e[tag=d1d,nbt={Health:20.0f}] run say FALLO y no al de detrás
summon voltaje_cromo:voluntario -4.5 -60 0.5 {Tags:["d2"],PersistenceRequired:1b,NoAI:1b,Rotation:[0f,0f]}
voltaje_cromo poner @e[tag=d2,limit=1] latigo_energia legendario
summon minecraft:husk -4.5 -60 12.5 {Tags:["d2a"],PersistenceRequired:1b,attributes:[{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.follow_range",base:0.0d}]}
voltaje_cromo usar @e[tag=d2,limit=1] especial
summon voltaje_cromo:voluntario 10.5 -60 0.5 {Tags:["d3"],PersistenceRequired:1b,NoAI:1b,Rotation:[0f,0f]}
voltaje_cromo poner @e[tag=d3,limit=1] brazos_gorila legendario
summon minecraft:husk 13.5 -60 0.5 {Tags:["d3a"],PersistenceRequired:1b,attributes:[{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.follow_range",base:0.0d}]}
summon minecraft:husk 8.5 -60 2.5 {Tags:["d3b"],PersistenceRequired:1b,attributes:[{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.follow_range",base:0.0d}]}
summon minecraft:husk 10.5 -60 12.5 {Tags:["d3c"],PersistenceRequired:1b,NoAI:1b}
voltaje_cromo usar @e[tag=d3,limit=1] suelo
execute unless entity @e[tag=d3a,nbt={Health:20.0f}] run say OK el golpe en el suelo alcanza a los de alrededor
execute if entity @e[tag=d3a,nbt={Health:20.0f}] run say FALLO el golpe en el suelo alcanza a los de alrededor
execute if entity @e[tag=d3c,nbt={Health:20.0f}] run say OK y no a los de lejos
execute unless entity @e[tag=d3c,nbt={Health:20.0f}] run say FALLO y no a los de lejos
summon voltaje_cromo:voluntario 24.5 -60 0.5 {Tags:["d4"],PersistenceRequired:1b,NoAI:1b,Rotation:[0f,0f]}
voltaje_cromo poner @e[tag=d4,limit=1] brazos_gorila legendario
summon minecraft:husk 24.5 -60 2.7 {Tags:["d4a"],PersistenceRequired:1b,attributes:[{id:"minecraft:generic.movement_speed",base:0.0d},{id:"minecraft:generic.follow_range",base:0.0d}]}
voltaje_cromo usar @e[tag=d4,limit=1] especial @e[tag=d4a,limit=1]
summon voltaje_cromo:voluntario 34.5 -60 0.5 {Tags:["d5"],PersistenceRequired:1b,NoAI:1b,Rotation:[0f,0f]}
voltaje_cromo poner @e[tag=d5,limit=1] cuchillas_mantis legendario
summon minecraft:husk 34.5 -60 1.6 {Tags:["d5a"],PersistenceRequired:1b,NoAI:1b}
voltaje_cromo usar @e[tag=d5,limit=1] especial
summon voltaje_cromo:voluntario 46.5 -60 0.5 {Tags:["d6"],PersistenceRequired:1b,NoAI:1b,Rotation:[0f,0f]}
voltaje_cromo poner @e[tag=d6,limit=1] lanzamisiles legendario
summon minecraft:husk 43.5 -60 16.5 {Tags:["d6a"],PersistenceRequired:1b,NoAI:1b}
summon minecraft:husk 46.5 -60 17.5 {Tags:["d6b"],PersistenceRequired:1b,NoAI:1b}
summon minecraft:husk 49.5 -60 16.5 {Tags:["d6c"],PersistenceRequired:1b,NoAI:1b}
tag @e[tag=d6] add mira
execute as @e[tag=d6,limit=1] at @s run tp @s ~ ~ ~ 0 0
execute store result score cr prueba run voltaje_cromo usar @e[tag=d6,limit=1] misiles
execute if score cr prueba matches 1 run say OK el lanzamisiles dispara
execute unless score cr prueba matches 1 run say FALLO el lanzamisiles dispara
execute store result score cr prueba run voltaje_cromo usar @e[tag=d6,limit=1] misiles
execute if score cr prueba matches 0 run say OK y tiene que recargar
execute unless score cr prueba matches 0 run say FALLO y tiene que recargar
schedule function prueba:cromo_armas_lanzar 1s
