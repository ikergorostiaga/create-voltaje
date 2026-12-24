summon marker ~ ~ ~ {Tags:["r"]}
summon voltaje_espacio:rover ~ ~0.2 ~ {Tags:["rov"],Energia:290000,Aire:1500,Rotation:[0f,0f]}
summon armor_stand ~7 ~ ~ {Tags:["prop"],ShowArms:1b,NoBasePlate:1b,Rotation:[0f,0f]}
summon armor_stand ~9 ~ ~ {Tags:["prop"],ShowArms:1b,NoBasePlate:1b,Rotation:[180f,0f]}
item replace entity @e[tag=prop] armor.head with voltaje_espacio:casco_espacial
item replace entity @e[tag=prop] armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @e[tag=prop] armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @e[tag=prop] armor.feet with voltaje_espacio:botas_espaciales
item replace entity @e[tag=prop] armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:propulsores=true,voltaje_espacio:oxigeno=640]
