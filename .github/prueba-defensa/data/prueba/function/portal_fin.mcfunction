execute in voltaje_espacio:luna if block -40 250 -40 air if block -40 251 -43 air run say OK al romper un trozo cae todo el portal
execute in voltaje_espacio:luna unless block -40 250 -40 air run say FALLO al romper un trozo cae todo el portal
execute in overworld if data block 555 -60 555 {Fase:0} run say OK y el otro se cierra
execute in overworld unless data block 555 -60 555 {Fase:0} run say FALLO y el otro se cierra
forceload remove 540 540 571 571
