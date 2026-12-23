execute if entity @e[tag=orb,nbt={Health:1000f}] run say FALLO el artillero da en la mira
execute unless entity @e[tag=orb,nbt={Health:1000f}] run say OK el artillero da en la mira
execute as @a run ride @s dismount
tp @a 58 -57 -86 40 25
say ESCENA 67
