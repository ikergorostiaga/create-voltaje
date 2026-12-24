schedule clear prueba:base_cuenta
execute in voltaje_espacio:luna run data get block 0 221 41
execute in voltaje_espacio:luna run data get block 7 221 41
execute if score #una prueba matches 20.. run say OK se abre una compuerta
execute unless score #una prueba matches 20.. run say FALLO se abre una compuerta
execute if score #otra prueba matches 20.. run say OK y luego la de enfrente
execute unless score #otra prueba matches 20.. run say FALLO y luego la de enfrente
execute if score #ambas prueba matches 0 run say OK pero nunca las dos a la vez
execute unless score #ambas prueba matches 0 run say FALLO pero nunca las dos a la vez
execute in voltaje_espacio:luna run setblock -1 221 42 air
execute in voltaje_espacio:luna run setblock 8 221 42 air
execute store result score #a prueba run attribute @e[tag=gdentro,limit=1] minecraft:generic.gravity get 10000
execute store result score #b prueba run attribute @e[tag=gfuera,limit=1] minecraft:generic.gravity get 10000
execute if score #a prueba matches -1..1 run say OK la gravedad llega a la otra punta de la habitación
execute unless score #a prueba matches -1..1 run say FALLO la gravedad llega a la otra punta de la habitación
execute if score #b prueba matches 130..140 run say OK y no sale de ella
execute unless score #b prueba matches 130..140 run say FALLO y no sale de ella
execute in voltaje_espacio:luna if block -23 221 50 voltaje_espacio:huerto_espacial{Cerrada:1b,Marcha:1b,Llena:74} run say OK el huerto llena de aire su habitación
execute in voltaje_espacio:luna unless block -23 221 50 voltaje_espacio:huerto_espacial{Cerrada:1b,Marcha:1b,Llena:74} run say FALLO el huerto llena de aire su habitación
execute in voltaje_espacio:luna if entity @e[tag=hvive,nbt={Health:20.0f}] run say OK y se respira
execute in voltaje_espacio:luna unless entity @e[tag=hvive,nbt={Health:20.0f}] run say FALLO y se respira
execute in voltaje_espacio:luna if block -23 221 50 voltaje_espacio:huerto_espacial{Cosecha:{Items:[{id:"minecraft:carrot"}]}} run say OK el huerto cosecha solo
execute in voltaje_espacio:luna unless block -23 221 50 voltaje_espacio:huerto_espacial{Cosecha:{Items:[{id:"minecraft:carrot"}]}} run say FALLO el huerto cosecha solo
execute in voltaje_espacio:luna if block -13 221 50 voltaje_espacio:huerto_espacial{Volumen:268,Activos:2} run say OK un huerto y un generador se suman
execute in voltaje_espacio:luna unless block -13 221 50 voltaje_espacio:huerto_espacial{Volumen:268,Activos:2} run say FALLO un huerto y un generador se suman
execute in voltaje_espacio:luna if entity @e[tag=hlejos,nbt={Health:20.0f}] run say OK y llegan a las dos puntas
execute in voltaje_espacio:luna unless entity @e[tag=hlejos,nbt={Health:20.0f}] run say FALLO y llegan a las dos puntas
execute in voltaje_espacio:luna if entity @e[tag=hlejos2,nbt={Health:20.0f}] run say OK también a la otra
execute in voltaje_espacio:luna unless entity @e[tag=hlejos2,nbt={Health:20.0f}] run say FALLO también a la otra
execute if entity @e[tag=rvivo,nbt={Health:20.0f}] run say OK dentro del rover se respira
execute unless entity @e[tag=rvivo,nbt={Health:20.0f}] run say FALLO dentro del rover se respira
execute store result score #a prueba run data get entity @e[tag=rcarga,limit=1] Energia
execute store result score #b prueba run data get entity @e[tag=rover,limit=1] Energia
execute if score #a prueba matches 5000.. run say OK el poste de carga de Voltaje carga el rover
execute unless score #a prueba matches 5000.. run say FALLO el poste de carga de Voltaje carga el rover
execute as @e[tag=rover,limit=1] run data get entity @s
execute as @e[tag=rcarga,limit=1] run data get entity @s Energia
schedule function prueba:base_fin 4s
execute in voltaje_espacio:luna run data get block -23 221 41
execute in voltaje_espacio:luna run data get block -23 221 50
execute in voltaje_espacio:luna run data get block -13 221 50
execute in voltaje_espacio:luna run data get block -13 221 58
