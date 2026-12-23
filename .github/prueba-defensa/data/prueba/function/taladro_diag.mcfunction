execute as @e[tag=taladro] run say sigue aquí (taladro)
execute as @e[tag=taladro] run data get entity @s Pos
execute as @e[tag=taladro] run data get entity @s Health
data get block 0 -60 0 EnCurso
execute if block 3 -59 0 voltaje_defensa:muro_blindado[grietas=0] run say sigue aquí (muro entero)
schedule function prueba:taladro_diag 60t
