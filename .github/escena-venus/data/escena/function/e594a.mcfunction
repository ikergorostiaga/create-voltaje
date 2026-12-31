say ESCENA 594
execute as @a at @s run voltaje_espacio venus agrietar
execute at @a store result score a prueba run voltaje_espacio venus estado
execute if score a prueba matches 6 run say OK con frío se le abre el pecho
execute unless score a prueba matches 6 run say FALLO con frío se le abre el pecho
schedule function escena:e594b 4s
schedule function escena:e594c 9s
schedule function escena:fin 14s
