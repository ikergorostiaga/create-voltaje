execute as @e[tag=epresa] run data get entity @s Health
execute unless score #caza prueba matches 1 run say FALLO el leviatán caza
execute if score #caza prueba matches 1 run say OK el leviatán caza
execute as @e[type=voltaje_espacio:leviatan] run data get entity @s Pos
execute as @e[type=voltaje_espacio:leviatan] run data get entity @s Health
damage @e[type=voltaje_espacio:leviatan,limit=1] 5000 minecraft:generic_kill
