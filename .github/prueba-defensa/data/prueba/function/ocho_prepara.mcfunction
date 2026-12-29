execute if data block 0 -60 0 {Fase:1} run say OK un pulso empieza la guerra contra la Máquina
execute unless data block 0 -60 0 {Fase:1} run say FALLO un pulso empieza la guerra contra la Máquina
data modify storage prueba:guerra x set from block 0 -60 0 RivalX
data modify storage prueba:guerra y set from block 0 -60 0 RivalY
data modify storage prueba:guerra z set from block 0 -60 0 RivalZ
