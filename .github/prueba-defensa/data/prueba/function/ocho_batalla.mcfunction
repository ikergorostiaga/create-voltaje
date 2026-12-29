execute if data block 0 -60 0 {Fase:2} run say OK al acabar la cuenta empieza la batalla
execute unless data block 0 -60 0 {Fase:2} run say FALLO al acabar la cuenta empieza la batalla
function prueba:ocho_fuerte with storage prueba:guerra
# sin escudo, para ver si llegan
data merge block 0 -60 0 {Escudo:0f,Energy:0}
schedule function prueba:ocho_salen 9s
schedule function prueba:ocho_llegan 50s
