execute if block 3 -59 0 air run say OK el taladrador del este abre un agujero
execute unless block 3 -59 0 air run say FALLO el taladrador del este abre un agujero
execute if block -3 -59 0 air run say OK el taladrador del oeste abre un agujero
execute unless block -3 -59 0 air run say FALLO el taladrador del oeste abre un agujero
execute if block 0 -59 3 air run say OK el taladrador del sur abre un agujero
execute unless block 0 -59 3 air run say FALLO el taladrador del sur abre un agujero
execute if block 0 -59 -3 air run say OK el taladrador del norte abre un agujero
execute unless block 0 -59 -3 air run say FALLO el taladrador del norte abre un agujero
execute as @e[tag=taladro] at @s run say el taladrador sigue vivo
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
setblock 0 -60 1 air
data merge block 0 -60 0 {EnCurso:0b,Oleada:10,Vida:200,Energy:0}
scoreboard players set bomba prueba 0
schedule function prueba:dirigible 3s
