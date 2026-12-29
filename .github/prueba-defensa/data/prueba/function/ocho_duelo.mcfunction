execute if data block 0 -60 0 {Fase:2,RivalX:60} run say OK dos núcleos se retan y empieza su guerra
execute unless data block 0 -60 0 {Fase:2,RivalX:60} run say FALLO dos núcleos se retan y empieza su guerra
execute if data block 60 -60 0 {Fase:2,RivalX:0} run say OK el retado también entra en guerra
execute unless data block 60 -60 0 {Fase:2,RivalX:0} run say FALLO el retado también entra en guerra
data merge block 60 -60 0 {Escudo:10f,Vida:400f,Energy:0}
summon tnt 60.5 -57.8 0.5 {fuse:2}
schedule function prueba:ocho_duelo2 2s
