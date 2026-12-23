scoreboard players set dano prueba 0
data merge block 0 -60 0 {EnCurso:0b,Oleada:10,Vida:200,Energy:0}
setblock 0 -60 1 redstone_block
schedule function prueba:dirigible_bomba 1s
schedule function prueba:dirigible_mirar 22s
