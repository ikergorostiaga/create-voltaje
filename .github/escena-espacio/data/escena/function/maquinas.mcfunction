summon marker ~ ~ ~ {Tags:["m"]}
fill ~-7 ~-1 ~-7 ~7 ~-1 ~7 voltaje_espacio:ladrillos_lunares
fill ~-7 ~ ~-7 ~7 ~8 ~7 air
setblock ~-3 ~ ~ voltaje_espacio:generador_oxigeno
data merge block ~-3 ~ ~ {Energia:200000,Radio:7,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_lunar",count:8}]}}
setblock ~ ~ ~ voltaje_espacio:generador_gravedad
data merge block ~ ~ ~ {Energia:200000,Modo:0,Radio:6}
setblock ~3 ~ ~ voltaje_espacio:generador_helio
data merge block ~3 ~ ~ {Cristales:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:helio3",count:6}]}}
setblock ~-6 ~ ~-5 voltaje_espacio:bandera[facing=south]{Color:14}
setblock ~-3 ~ ~-5 voltaje_espacio:bandera[facing=south]{Color:11}
setblock ~ ~ ~-5 voltaje_espacio:bandera[facing=south]{Color:4}
setblock ~3 ~ ~-5 voltaje_espacio:bandera[facing=south]{Color:0}
summon armor_stand ~-1.5 ~ ~4.5 {Tags:["traje"],ShowArms:1b,NoBasePlate:1b,Rotation:[0f,0f]}
summon armor_stand ~0.5 ~ ~4.5 {Tags:["traje"],ShowArms:1b,NoBasePlate:1b,Rotation:[180f,0f]}
summon armor_stand ~2.5 ~ ~4.5 {Tags:["traje"],ShowArms:1b,NoBasePlate:1b,Rotation:[90f,0f]}
item replace entity @e[tag=traje] armor.head with voltaje_espacio:casco_espacial
item replace entity @e[tag=traje] armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @e[tag=traje] armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @e[tag=traje] armor.feet with voltaje_espacio:botas_espaciales
