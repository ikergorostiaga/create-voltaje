execute if entity @e[type=item,nbt={Item:{id:"voltaje_espacio:corazon_reina"}}] run say OK la reina suelta su corazón
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_espacio:corazon_reina"}}] run say FALLO la reina suelta su corazón
kill @e[tag=selenita]
kill @e[tag=larva]
kill @e[tag=caido]
execute in voltaje_espacio:luna run kill @e[type=item,distance=0..,x=-42,y=200,z=-22]
