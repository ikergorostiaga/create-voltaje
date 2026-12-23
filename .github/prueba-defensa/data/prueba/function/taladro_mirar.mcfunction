execute if block 3 -59 0 air run say OK el taladrador abre un agujero
execute unless block 3 -59 0 air run say FALLO el taladrador abre un agujero
execute as @e[tag=taladro] at @s run say el taladrador sigue vivo
schedule clear prueba:taladro_diag
kill @e[type=!player]
setblock 0 -60 1 air
data merge block 0 -60 0 {EnCurso:0b,Oleada:10,Vida:200,Energy:0}
scoreboard players set bomba prueba 0
schedule function prueba:dirigible 3s
