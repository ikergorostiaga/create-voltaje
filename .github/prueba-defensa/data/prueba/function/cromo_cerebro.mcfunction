# Voltaje: Cromo 0.2: la cámara lenta, la furia, el hackeo y la humanidad
summon voltaje_cromo:voluntario -10.5 -60 0.5 {Tags:["e1"],PersistenceRequired:1b,NoAI:1b,Rotation:[0f,0f]}
voltaje_cromo poner @e[tag=e1,limit=1] acelerador legendario
execute store result score cr prueba run voltaje_cromo usar @e[tag=e1,limit=1] lento
execute if score cr prueba matches 1 run say OK la cámara lenta se enciende
execute unless score cr prueba matches 1 run say FALLO la cámara lenta se enciende
summon item -10.5 -60 4.5 {Tags:["e1a"],Item:{id:"minecraft:stone",count:1},Age:0s}
summon item 78.5 -60 4.5 {Tags:["e1b"],Item:{id:"minecraft:stone",count:1},Age:0s}
summon minecraft:husk 24.5 -60 0.5 {Tags:["e2"],PersistenceRequired:1b,NoAI:1b}
voltaje_cromo poner @e[tag=e2,limit=1] berserker legendario
execute store result score cr prueba run voltaje_cromo usar @e[tag=e2,limit=1] furia
execute if score cr prueba matches 1 run say OK la furia se enciende
execute unless score cr prueba matches 1 run say FALLO la furia se enciende
summon voltaje_cromo:voluntario 40.5 -60 0.5 {Tags:["e3"],PersistenceRequired:1b,NoAI:1b,Rotation:[0f,0f]}
voltaje_cromo poner @e[tag=e3,limit=1] cubierta_hackeo legendario
summon minecraft:husk 40.5 -60 9.5 {Tags:["e3a","e3z"],PersistenceRequired:1b}
summon minecraft:husk 42.5 -60 12.5 {Tags:["e3b","e3z"],PersistenceRequired:1b}
summon minecraft:husk 38.5 -60 12.5 {Tags:["e3c","e3z"],PersistenceRequired:1b}
execute store result score cr prueba run voltaje_cromo usar @e[tag=e3,limit=1] hackeo
execute if score cr prueba matches 1 run say OK empieza a subir el virus
execute unless score cr prueba matches 1 run say FALLO empieza a subir el virus
setblock 56 -60 5 minecraft:iron_door[facing=north,half=lower]
setblock 56 -59 5 minecraft:iron_door[facing=north,half=upper]
summon voltaje_cromo:voluntario 56.5 -60 0.5 {Tags:["e4"],PersistenceRequired:1b,NoAI:1b,Rotation:[0f,0f]}
voltaje_cromo poner @e[tag=e4,limit=1] cubierta_hackeo comun
execute store result score cr prueba run voltaje_cromo usar @e[tag=e4,limit=1] hackeo
execute if score cr prueba matches 1 run say OK la puerta de hierro se puede hackear
execute unless score cr prueba matches 1 run say FALLO la puerta de hierro se puede hackear
setblock 64 -60 5 minecraft:stone
setblock 64 -59 5 voltaje_defensa:torreta_ametralladora
summon voltaje_cromo:voluntario 64.5 -60 0.5 {Tags:["e5"],PersistenceRequired:1b,NoAI:1b,Rotation:[0f,0f]}
voltaje_cromo poner @e[tag=e5,limit=1] cubierta_hackeo comun
execute store result score cr prueba run voltaje_cromo usar @e[tag=e5,limit=1] hackeo
execute if score cr prueba matches 1 run say OK la torreta se puede hackear
execute unless score cr prueba matches 1 run say FALLO la torreta se puede hackear
summon voltaje_cromo:voluntario 72.5 -60 0.5 {Tags:["e6"],PersistenceRequired:1b,NoAI:1b,Rotation:[0f,0f]}
voltaje_cromo poner @e[tag=e6,limit=1] piernas_titanio comun
execute store result score cr prueba run voltaje_cromo humanidad @e[tag=e6,limit=1]
execute if score cr prueba matches 89 run say OK unas piernas de titanio comunes se llevan 11 de humanidad
execute unless score cr prueba matches 89 run say FALLO unas piernas de titanio comunes se llevan 11 de humanidad
voltaje_cromo poner @e[tag=e6,limit=1] piernas_titanio legendario
execute store result score cr prueba run voltaje_cromo humanidad @e[tag=e6,limit=1]
execute if score cr prueba matches 93 run say OK y las legendarias, 7
execute unless score cr prueba matches 93 run say FALLO y las legendarias, 7
schedule function prueba:cromo_cerebro_mirar 5s
