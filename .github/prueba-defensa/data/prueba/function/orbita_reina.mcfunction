execute if entity @e[type=voltaje_espacio:reina_selenita] run say OK del capullo sale la reina
execute unless entity @e[type=voltaje_espacio:reina_selenita] run say FALLO del capullo sale la reina
execute in voltaje_espacio:luna if block -42 200 -22 air run say OK y el capullo se rompe
execute in voltaje_espacio:luna unless block -42 200 -22 air run say FALLO y el capullo se rompe
execute if entity @e[tag=selenita] run say OK los selenitas aguantan en la Luna
execute unless entity @e[tag=selenita] run say FALLO los selenitas aguantan en la Luna
execute if entity @e[tag=larva] run say OK y las larvas
execute unless entity @e[tag=larva] run say FALLO y las larvas
execute as @e[tag=caido] run data get entity @s Pos
execute as @e[tag=caido] run data get entity @s Motion
execute in overworld if entity @e[tag=caido,distance=0..] run say OK lo que cae de la estación llega a la Tierra
execute in overworld unless entity @e[tag=caido,distance=0..] run say FALLO lo que cae de la estación llega a la Tierra
tag @e[type=voltaje_espacio:reina_selenita] add luna
kill @e[type=voltaje_espacio:reina_selenita]
schedule function prueba:orbita_corazon 1s
