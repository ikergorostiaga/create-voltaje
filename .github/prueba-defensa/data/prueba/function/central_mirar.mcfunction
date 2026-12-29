execute store result score #q prueba if entity @e[type=voltaje:rodador,x=760,y=-60,z=760,dx=48,dy=20,dz=50]
execute if score #q prueba matches 5 run say OK los rodadores vigilan el sótano
execute unless score #q prueba matches 5 run say FALLO los rodadores vigilan el sótano
execute if data entity @e[tag=cargos,limit=1] {Despierto:0b} run say OK Argos espera dormido
execute unless data entity @e[tag=cargos,limit=1] {Despierto:0b} run say FALLO Argos espera dormido
execute store result score #q prueba run data get entity @e[tag=cbarrera,limit=1] Health
execute unless entity @e[tag=cbarrera] run scoreboard players set #q prueba 0
execute if score #q prueba matches ..9 run say OK la barrera láser quema a quien la cruza
execute unless score #q prueba matches ..9 run say FALLO la barrera láser quema a quien la cruza
kill @e[tag=cbarrera]
# y ahora se despierta, con un golem delante
summon iron_golem 784.5 -57 794.5 {Health:900f,Tags:["luna","cgolem"],PersistenceRequired:1b,NoAI:1b,attributes:[{id:"minecraft:generic.max_health",base:900}]}
data merge entity @e[tag=cargos,limit=1] {Despierto:1b}
schedule function prueba:central_pelea 14s
