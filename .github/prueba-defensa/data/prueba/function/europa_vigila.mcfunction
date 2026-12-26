tag @e[type=voltaje_espacio:leviatan] add luna
tag @e[type=item,nbt={Item:{id:"voltaje_espacio:corazon_leviatan"}}] add luna
tag @e[type=item,nbt={Item:{id:"voltaje_espacio:tridente_leviatan"}}] add luna
execute in voltaje_espacio:europa if entity @e[tag=ecerdo,x=0,y=259,z=0,dx=31,dy=60,dz=15] run scoreboard players set #salto prueba 1
execute as @e[tag=epresa] unless entity @s[nbt={Health:100.0f}] run scoreboard players set #caza prueba 1
schedule function prueba:europa_vigila 5t
