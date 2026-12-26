schedule clear prueba:europa_vigila
execute if entity @e[type=item,nbt={Item:{id:"voltaje_espacio:corazon_leviatan"}}] run say OK el leviatán suelta su corazón
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_espacio:corazon_leviatan"}}] run say FALLO el leviatán suelta su corazón
execute if entity @e[type=item,nbt={Item:{id:"voltaje_espacio:tridente_leviatan"}}] run say OK y su tridente
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_espacio:tridente_leviatan"}}] run say FALLO y su tridente
execute unless entity @e[type=voltaje_espacio:leviatan] run say OK y desaparece
execute if entity @e[type=voltaje_espacio:leviatan] run say FALLO y desaparece
execute if score #salto prueba matches 1 run say OK el géiser lanza lo que tiene encima
execute unless score #salto prueba matches 1 run say FALLO el géiser lanza lo que tiene encima
kill @e[tag=ecerdo]
kill @e[tag=ebat]
kill @e[tag=epas]
kill @e[tag=emed]
kill @e[tag=erape]
kill @e[tag=ediana]
kill @e[tag=epresa]
execute in voltaje_espacio:europa run forceload remove all
say OK (dato) lo de Europa está visto
