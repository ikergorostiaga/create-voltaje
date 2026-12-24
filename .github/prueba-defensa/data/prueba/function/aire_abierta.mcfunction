execute in voltaje_espacio:luna if block -47 221 43 iron_door[open=true] run say OK la puerta se abre
execute in voltaje_espacio:luna unless block -47 221 43 iron_door[open=true] run say FALLO la puerta se abre
execute in voltaje_espacio:luna if block -59 221 41 voltaje_espacio:generador_oxigeno{Cerrada:1b,Llena:179} run say OK con la puerta abierta el aire aguanta unos segundos
execute in voltaje_espacio:luna unless block -59 221 41 voltaje_espacio:generador_oxigeno{Cerrada:1b,Llena:179} run say FALLO con la puerta abierta el aire aguanta unos segundos
execute in voltaje_espacio:luna if block -59 221 50 voltaje_espacio:generador_oxigeno{Volumen:298,Activos:2} run say OK dos generadores
execute in voltaje_espacio:luna unless block -59 221 50 voltaje_espacio:generador_oxigeno{Volumen:298,Activos:2} run say FALLO dos generadores
execute in voltaje_espacio:luna if block -59 221 50 voltaje_espacio:generador_oxigeno{Llena:149} run say OK se reparten la habitación
execute in voltaje_espacio:luna unless block -59 221 50 voltaje_espacio:generador_oxigeno{Llena:149} run say FALLO se reparten la habitación
execute in voltaje_espacio:luna if block -50 221 50 voltaje_espacio:generador_oxigeno{Llena:149} run say OK a partes iguales
execute in voltaje_espacio:luna unless block -50 221 50 voltaje_espacio:generador_oxigeno{Llena:149} run say FALLO a partes iguales
execute in voltaje_espacio:luna if block -43 221 41 voltaje_espacio:generador_oxigeno{Cerrada:1b} run say OK al tapar el agujero se vuelve a llenar
execute in voltaje_espacio:luna unless block -43 221 41 voltaje_espacio:generador_oxigeno{Cerrada:1b} run say FALLO al tapar el agujero se vuelve a llenar
execute in voltaje_espacio:luna if block -33 221 52 voltaje_espacio:generador_oxigeno{Activos:2} run say OK el segundo se une al tener energía
execute in voltaje_espacio:luna unless block -33 221 52 voltaje_espacio:generador_oxigeno{Activos:2} run say FALLO el segundo se une al tener energía
