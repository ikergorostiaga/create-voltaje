# el cráter, y otro rayo de noche y desde más lejos
execute at @e[tag=diana] run tp @a ~14 ~14 ~14 facing ~ ~-3 ~
execute if entity @e[tag=blanco] run say FALLO el rayo orbital acaba con todos
execute unless entity @e[tag=blanco] run say OK el rayo orbital acaba con todos
say ESCENA 15
schedule function escena:e16 6s
