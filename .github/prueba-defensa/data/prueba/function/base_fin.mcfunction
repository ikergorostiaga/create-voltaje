execute in voltaje_espacio:luna if block 0 222 42 voltaje_espacio:compuerta_esclusa[open=false] run say OK sin redstone se cierra
execute in voltaje_espacio:luna unless block 0 222 42 voltaje_espacio:compuerta_esclusa[open=false] run say FALLO sin redstone se cierra
execute in voltaje_espacio:luna if block 7 222 42 voltaje_espacio:compuerta_esclusa[open=false] run say OK la otra también
execute in voltaje_espacio:luna unless block 7 222 42 voltaje_espacio:compuerta_esclusa[open=false] run say FALLO la otra también
