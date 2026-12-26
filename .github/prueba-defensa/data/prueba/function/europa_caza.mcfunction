execute as @e[tag=epresa] run data get entity @s Health
execute if entity @e[tag=epresa,nbt={Health:100.0f}] run say FALLO el leviatán caza
execute unless entity @e[tag=epresa,nbt={Health:100.0f}] run say OK el leviatán caza
execute as @e[type=voltaje_espacio:leviatan] run data get entity @s Health
damage @e[type=voltaje_espacio:leviatan,limit=1] 5000 minecraft:generic_kill
