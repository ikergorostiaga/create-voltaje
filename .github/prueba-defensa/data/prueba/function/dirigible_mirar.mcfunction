execute store result storage prueba:v dano int 1 run scoreboard players get dano prueba
function prueba:decir with storage prueba:v
execute if entity @e[type=voltaje_defensa:dirigible] run say OK el Dirigible viene en la oleada 10
execute unless entity @e[type=voltaje_defensa:dirigible] run say FALLO el Dirigible viene en la oleada 10
execute unless entity @e[type=voltaje_defensa:coloso_asedio] run say OK en la 10 no viene el Coloso
execute if score bomba prueba matches 1 run say OK el Dirigible suelta bombas
execute unless score bomba prueba matches 1 run say FALLO el Dirigible suelta bombas
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player,type=!voltaje_defensa:dirigible]
setblock 6 -60 6 voltaje_defensa:torreta_antiaerea
data merge block 6 -60 6 {Energy:100000,MejDano:4,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:misil",count:64}]}}
setblock -6 -60 6 voltaje_defensa:torreta_antiaerea
data merge block -6 -60 6 {Energy:100000,MejDano:4,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:misil",count:64}]}}
setblock 6 -60 -6 voltaje_defensa:torreta_antiaerea
data merge block 6 -60 -6 {Energy:100000,MejDano:4,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:misil",count:64}]}}
schedule function prueba:dirigible_fin 40s
