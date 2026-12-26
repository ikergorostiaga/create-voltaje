execute store result score #q prueba run execute in voltaje_espacio:asteroides run fill 38 238 38 46 248 46 minecraft:packed_ice replace voltaje_espacio:hielo_cometa
execute if score #q prueba matches ..290 run say OK la nave minera pica el hielo
execute unless score #q prueba matches ..290 run say FALLO la nave minera pica el hielo
execute if entity @e[tag=anave,nbt={Items:[{id:"voltaje_espacio:hielo_cometa"}]}] run say OK y lo guarda en la bodega
execute unless entity @e[tag=anave,nbt={Items:[{id:"voltaje_espacio:hielo_cometa"}]}] run say FALLO y lo guarda en la bodega
execute store result score #q prueba run data get entity @e[tag=anave,limit=1] Energia
execute if score #q prueba matches ..599999 run say OK gastando batería
execute unless score #q prueba matches ..599999 run say FALLO gastando batería
execute if entity @e[tag=anave_piloto,nbt={Health:20.0f}] run say OK dentro de la nave se respira
execute unless entity @e[tag=anave_piloto,nbt={Health:20.0f}] run say FALLO dentro de la nave se respira
execute store result score #q prueba run data get entity @e[tag=apresa,limit=1] Health
data get entity @e[tag=adron,limit=1] Pos
execute if score #q prueba matches ..99 run say OK el dron rebelde dispara
execute unless score #q prueba matches ..99 run say FALLO el dron rebelde dispara
