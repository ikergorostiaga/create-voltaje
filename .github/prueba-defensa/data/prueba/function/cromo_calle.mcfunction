# Voltaje: Cromo 0.3: la calle
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -20 -60 -8 86 -55 40 air
fill -20 -54 -8 86 -49 40 air
fill -20 -48 -8 86 -43 40 air
fill -20 -42 -8 86 -38 40 air
execute store result score cr prueba positioned -10.5 -60 0.5 run voltaje_cromo calle
execute if score cr prueba matches 0 run say OK la katana, la pistola, la moto, el contrato y la patrulla
execute unless score cr prueba matches 0 run say FALLO la katana, la pistola, la moto, el contrato y la patrulla
summon voltaje_cromo:pandillero 60.5 -60 0.5 {Tags:["g1"],PersistenceRequired:1b,Rotation:[0f,0f],Banda:0,Clase:1}
summon voltaje_cromo:pandillero 60.5 -60 12.5 {Tags:["g2"],PersistenceRequired:1b,Rotation:[180f,0f],Banda:1,Clase:0,NoAI:1b}
summon voltaje_cromo:pandillero 30.5 -60 0.5 {Tags:["g3"],PersistenceRequired:1b,Rotation:[0f,0f],Banda:0,Clase:0}
summon voltaje_cromo:pandillero 30.5 -60 7.5 {Tags:["g4"],PersistenceRequired:1b,Rotation:[180f,0f],Banda:1,Clase:0,NoAI:1b}
schedule function prueba:cromo_calle_mirar 7s
