execute if data block 0 -60 0 {EnCurso:0b,Oleada:9} run say OK la noche pirata se supera al acabar con todos
execute unless data block 0 -60 0 {EnCurso:0b,Oleada:9} run say FALLO la noche pirata se supera al acabar con todos
data get block 0 -60 0
setblock 1 -60 0 air
setblock 1 -60 -100 air
setblock 0 -60 0 air
fill -75 -60 25 0 -57 95 air
fill 1 -60 25 75 -57 95 air
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!player]
schedule function prueba:gusano 2s
