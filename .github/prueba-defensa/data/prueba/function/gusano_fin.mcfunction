execute store result score vida prueba run data get block -40 -60 0 Vida
execute if score vida prueba matches ..199 run say OK el Gusano ataca al núcleo
execute unless score vida prueba matches ..199 run say FALLO el Gusano ataca al núcleo
data get block -40 -60 0 Vida
execute as @e[type=voltaje_defensa:gusano_acero] run data get entity @s Pos
kill @e[type=item]
kill @e[type=voltaje_defensa:gusano_acero]
schedule function prueba:gusano_botin 2s
