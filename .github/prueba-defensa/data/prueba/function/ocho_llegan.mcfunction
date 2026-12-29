execute unless data block 0 -60 0 {Vida:400f} run say OK los enemigos de la Máquina dañan tu núcleo
execute if data block 0 -60 0 {Vida:400f} run say FALLO los enemigos de la Máquina dañan tu núcleo
data merge block 0 -60 0 {Vida:400f}
function prueba:ocho_golpe with storage prueba:guerra
schedule function prueba:ocho_herido 2s
