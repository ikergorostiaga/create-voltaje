execute store result score soldados prueba run execute if entity @e[type=voltaje_defensa:soldado_asalto,x=58,y=-64,z=-102,dx=30,dy=30,dz=30]
execute if score soldados prueba matches 10 run say OK la guarnición de la base sigue entera
execute unless score soldados prueba matches 10 run say FALLO la guarnición de la base sigue entera
scoreboard players get soldados prueba
execute if entity @e[type=voltaje_defensa:tanque,x=58,y=-64,z=-102,dx=30,dy=30,dz=30] run say OK la base tiene un tanque averiado
execute unless entity @e[type=voltaje_defensa:tanque,x=58,y=-64,z=-102,dx=30,dy=30,dz=30] run say FALLO la base tiene un tanque averiado
execute if entity @e[tag=asalto_robot,nbt={Health:40f}] run say FALLO el soldado de asalto dispara
execute unless entity @e[tag=asalto_robot,nbt={Health:40f}] run say OK el soldado de asalto dispara
execute if entity @e[tag=torreta_robot,nbt={Health:40f}] run say FALLO la torreta enemiga dispara
execute unless entity @e[tag=torreta_robot,nbt={Health:40f}] run say OK la torreta enemiga dispara
execute if entity @e[tag=torreta_zombi,nbt={Health:20f}] run say FALLO la torreta capturada dispara a los monstruos
execute unless entity @e[tag=torreta_zombi,nbt={Health:20f}] run say OK la torreta capturada dispara a los monstruos
execute if block 35 -60 90 air run say OK la torreta enemiga se rompe con una granada
execute unless block 35 -60 90 air run say FALLO la torreta enemiga se rompe con una granada
execute positioned -5 -60 96 if entity @e[type=voltaje_defensa:soldado_asalto,distance=..34,tag=!asalto,tag=!para] run say OK el Comandante llama a los paracaidistas
execute positioned -5 -60 96 unless entity @e[type=voltaje_defensa:soldado_asalto,distance=..34,tag=!asalto,tag=!para] run say FALLO el Comandante llama a los paracaidistas
execute if entity @e[tag=titan_robot,nbt={Health:40f}] run say FALLO el Titán pisa a quien tiene cerca
execute unless entity @e[tag=titan_robot,nbt={Health:40f}] run say OK el Titán pisa a quien tiene cerca
damage @e[tag=titan,limit=1] 240 voltaje_defensa:torreta
execute if entity @e[tag=titan,nbt={Rotas:1}] run say OK al Titán se le rompe una rodilla
execute unless entity @e[tag=titan,nbt={Rotas:1}] run say FALLO al Titán se le rompe una rodilla
data get entity @e[tag=titan,limit=1] Health
