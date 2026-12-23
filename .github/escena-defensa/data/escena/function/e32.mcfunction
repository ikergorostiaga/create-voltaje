execute if entity @e[type=voltaje_defensa:asiento_torreta] run say OK sigue sentado
execute unless entity @e[type=voltaje_defensa:asiento_torreta] run say FALLO sigue sentado
execute as @a run ride @s dismount
tp @a 14.5 -58 66 180 10
say ESCENA 32
schedule function escena:e10 9s
