execute unless data block 0 -60 0 {Escudo:0f} run say OK la energía carga el escudo del núcleo de guerra
execute if data block 0 -60 0 {Escudo:0f} run say FALLO la energía carga el escudo del núcleo de guerra
setblock 1 -60 0 redstone_block
schedule function prueba:ocho_prepara 3s
schedule function prueba:ocho_batalla 14s
