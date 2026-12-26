# el juego la pone a su altura (en la Luna, que tiene suelo de verdad: este mundo es plano y no cabe el sótano)
execute in voltaje_espacio:luna run place structure voltaje:central_nuclear 1000 100 1000
execute in voltaje_espacio:luna positioned 900 -64 900 as @e[type=voltaje:argos,dx=200,dy=380,dz=200] at @s unless block ~ ~19 ~ air if block ~ ~-1 ~ voltaje:plancha_oxidada run tag @s add cmundo
execute if entity @e[tag=cmundo] run say OK el juego sabe poner la central en el mundo
execute unless entity @e[tag=cmundo] run say FALLO el juego sabe poner la central en el mundo
execute in voltaje_espacio:luna positioned 900 -64 900 run kill @e[type=voltaje:argos,dx=200,dy=380,dz=200]
execute in voltaje_espacio:luna positioned 900 -64 900 run kill @e[type=voltaje:rodador,dx=200,dy=380,dz=200]
execute in voltaje_espacio:luna positioned 900 -64 900 run kill @e[type=voltaje:zombi_irradiado,dx=200,dy=380,dz=200]
execute in voltaje_espacio:luna run forceload remove 928 928 1071 1071
