execute in voltaje_espacio:luna if block 0 221 41 voltaje_espacio:compuerta_esclusa{Ancho:3,Alto:3} run say OK la compuerta sabe su tamaño
execute in voltaje_espacio:luna unless block 0 221 41 voltaje_espacio:compuerta_esclusa{Ancho:3,Alto:3} run say FALLO la compuerta sabe su tamaño
execute in voltaje_espacio:luna if block 0 221 41 voltaje_espacio:compuerta_esclusa[open=false]{Abriendo:0b} run say OK y sin nadie está cerrada
execute in voltaje_espacio:luna unless block 0 221 41 voltaje_espacio:compuerta_esclusa[open=false]{Abriendo:0b} run say FALLO y sin nadie está cerrada
execute in voltaje_espacio:luna run setblock -1 221 42 redstone_block
execute in voltaje_espacio:luna run setblock 8 221 42 redstone_block
function prueba:base_cuenta
