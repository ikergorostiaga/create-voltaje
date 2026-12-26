execute at @e[tag=plunar] run data modify storage escena:portal luna set from block ~ ~ ~ Id
execute at @e[tag=pmarte] run data modify storage escena:portal marte set from block ~ ~ ~ Id
execute as @e[tag=t1] at @s run data get block ~ ~ ~ Avance
execute as @e[type=marker] run data get entity @s Pos
execute if entity @e[tag=hielo] run say OK hielo
execute if entity @e[tag=carbono] run say OK carbono
execute if entity @e[tag=metal] run say OK metal
say MONTADO
