execute in voltaje_espacio:luna if block -59 221 41 voltaje_espacio:generador_oxigeno{Cerrada:0b,Llena:0} run say OK y luego se escapa
execute in voltaje_espacio:luna unless block -59 221 41 voltaje_espacio:generador_oxigeno{Cerrada:0b,Llena:0} run say FALLO y luego se escapa
execute in voltaje_espacio:luna run data get block -59 221 41
execute in voltaje_espacio:luna run data get block -50 221 50
