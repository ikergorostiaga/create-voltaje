# Voltaje: Cromo: los implantes en voluntarios, y el sillón de operaciones
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -12 -60 -6 40 -40 14 air
execute store result score cr prueba run voltaje_cromo revisar
execute if score cr prueba matches 0 run say OK todos los implantes se fabrican, se mejoran en la mesa de herrería y hay cromo en las mazmorras
execute unless score cr prueba matches 0 run say FALLO todos los implantes se fabrican, se mejoran en la mesa de herrería y hay cromo en las mazmorras
summon voltaje_cromo:voluntario -9.5 -60 0.5 {Tags:["c1"],PersistenceRequired:1b}
summon voltaje_cromo:voluntario -5.5 -60 0.5 {Tags:["c2"],PersistenceRequired:1b}
summon voltaje_cromo:voluntario -1.5 -60 0.5 {Tags:["c3"],PersistenceRequired:1b}
summon voltaje_cromo:voluntario 2.5 -60 0.5 {Tags:["c4"],PersistenceRequired:1b,NoAI:1b,Air:100s}
summon voltaje_cromo:voluntario 6.5 -60 0.5 {Tags:["c5"],PersistenceRequired:1b}
summon voltaje_cromo:voluntario 10.5 -60 0.5 {Tags:["c6"],PersistenceRequired:1b}
summon voltaje_cromo:voluntario 14.5 -60 0.5 {Tags:["c7"],PersistenceRequired:1b}
summon voltaje_cromo:voluntario 18.5 -60 0.5 {Tags:["c8"],PersistenceRequired:1b}
summon voltaje_cromo:voluntario 22.5 -60 0.5 {Tags:["c9"],PersistenceRequired:1b}
summon voltaje_cromo:voluntario 26.5 -60 0.5 {Tags:["c10"],PersistenceRequired:1b}
summon voltaje_cromo:voluntario 30.5 -60 0.5 {Tags:["c11"],PersistenceRequired:1b}
voltaje_cromo poner @e[tag=c1,limit=1] piel_blindada legendario
voltaje_cromo poner @e[tag=c2,limit=1] segundo_corazon legendario
voltaje_cromo poner @e[tag=c3,limit=1] branquias comun
voltaje_cromo poner @e[tag=c5,limit=1] nanobots legendario
voltaje_cromo poner @e[tag=c6,limit=1] piernas_titanio comun
voltaje_cromo poner @e[tag=c9,limit=1] columna_bateria legendario
voltaje_cromo poner @e[tag=c11,limit=1] ojo_nocturno raro
execute store result score cr prueba run attribute @e[tag=c1,limit=1] minecraft:generic.armor get
execute if score cr prueba matches 10 run say OK la piel blindada legendaria da 10 de armadura
execute unless score cr prueba matches 10 run say FALLO la piel blindada legendaria da 10 de armadura
execute store result score cr prueba run voltaje_cromo energia @e[tag=c9,limit=1]
execute if score cr prueba matches 600000 run say OK la columna legendaria guarda 600.000 FE
execute unless score cr prueba matches 600000 run say FALLO la columna legendaria guarda 600.000 FE
voltaje_cromo quitar @e[tag=c9,limit=1]
execute store result score cr prueba run voltaje_cromo energia @e[tag=c9,limit=1]
execute if score cr prueba matches ..25000 run say OK sin la columna, al cuerpo solo le caben 25.000 FE
execute unless score cr prueba matches ..25000 run say FALLO sin la columna, al cuerpo solo le caben 25.000 FE
damage @e[tag=c2,limit=1] 1000 minecraft:generic
execute if entity @e[tag=c2,nbt={Health:20.0f}] run say OK el segundo corazón revive con toda la vida
execute unless entity @e[tag=c2,nbt={Health:20.0f}] run say FALLO el segundo corazón revive con toda la vida
fill -3 -60 -1 -1 -56 1 glass
fill -2 -60 0 -2 -57 0 water
tp @e[tag=c3,limit=1] -2.5 -60 0.5
fill 1 -60 -1 3 -56 1 glass
fill 2 -60 0 2 -57 0 water
tp @e[tag=c4,limit=1] 2.5 -60 0.5
damage @e[tag=c5,limit=1] 12 minecraft:generic
tp @e[tag=c6,limit=1] 10.5 -40 0.5
tp @e[tag=c7,limit=1] 14.5 -40 0.5
summon minecraft:husk 22.5 -60 8.5 {Tags:["c8b"],PersistenceRequired:1b,NoAI:1b}
voltaje_cromo poner @e[tag=c8b,limit=1] camuflaje comun
execute store result score cr prueba run voltaje_cromo camuflar @e[tag=c8b,limit=1]
execute if score cr prueba matches 1 run say OK el camuflaje se enciende
execute unless score cr prueba matches 1 run say FALLO el camuflaje se enciende
execute store result score cr prueba run voltaje_cromo camuflar @e[tag=c8b,limit=1]
execute if score cr prueba matches 0 run say OK y no se puede volver a usar hasta que se recargue
execute unless score cr prueba matches 0 run say FALLO y no se puede volver a usar hasta que se recargue
execute store result score cr prueba run voltaje_cromo energia @e[tag=c8b,limit=1]
execute if score cr prueba matches 22000 run say OK camuflarse gasta 3.000 FE
execute unless score cr prueba matches 22000 run say FALLO camuflarse gasta 3.000 FE
summon minecraft:iron_golem 22.5 -60 11.5 {Tags:["c8g"],PersistenceRequired:1b}
setblock 34 -60 8 voltaje_cromo:sillon_operaciones[facing=south,parte=pies]
setblock 34 -60 9 voltaje_cromo:sillon_operaciones[facing=south,parte=cabecera]
setblock 35 -60 9 voltaje:cable
setblock 36 -60 9 voltaje:bateria_creativa
schedule function prueba:cromo_sillon 4s
