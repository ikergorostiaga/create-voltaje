execute in overworld run data get block 312 -60 310
execute in overworld if block 312 -60 310 voltaje_espacio:torre_carga[parte=0] run say OK la torre de carga se queda en pie
execute in overworld unless block 312 -60 310 voltaje_espacio:torre_carga[parte=0] run say FALLO la torre de carga se queda en pie
execute in overworld if block 312 -57 310 voltaje_espacio:torre_carga[parte=3] run say OK con sus cuatro bloques
execute in overworld unless block 312 -57 310 voltaje_espacio:torre_carga[parte=3] run say FALLO con sus cuatro bloques
execute if entity @e[tag=ccarga,nbt={Carga:{Items:[{id:"minecraft:diamond",count:7}]}}] run say OK la torre carga el cohete
execute unless entity @e[tag=ccarga,nbt={Carga:{Items:[{id:"minecraft:diamond",count:7}]}}] run say FALLO la torre carga el cohete
execute if entity @e[tag=ccarga,nbt={Gasolina:14000}] run say OK y la plataforma le da gasolina
execute unless entity @e[tag=ccarga,nbt={Gasolina:14000}] run say FALLO y la plataforma le da gasolina
