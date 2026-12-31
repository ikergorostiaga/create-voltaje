execute if data block 0 -60 0 {EnCurso:0b,Oleada:2} run say OK la invasión se supera al acabar con todos
execute unless data block 0 -60 0 {EnCurso:0b,Oleada:2} run say FALLO la invasión se supera al acabar con todos
data get block 0 -60 0
setblock 14 -60 1 air
setblock 14 -60 0 air
setblock 0 -60 0 air
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
schedule function prueba:siete 2s
