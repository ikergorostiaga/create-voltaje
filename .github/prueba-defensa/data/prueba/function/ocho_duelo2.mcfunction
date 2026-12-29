execute if data block 60 -60 0 {Escudo:0f,Vida:390f} run say OK el golpe lo para primero el escudo
execute unless data block 60 -60 0 {Escudo:0f,Vida:390f} run say FALLO el golpe lo para primero el escudo
data merge block 60 -60 0 {Vida:12f}
summon tnt 60.5 -57.8 0.5 {fuse:2}
schedule function prueba:ocho_fin 2s
