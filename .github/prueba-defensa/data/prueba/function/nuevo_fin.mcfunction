execute if block 91 -60 -100 voltaje_defensa:porton_blindado[fase=cerrado] run say OK el portón se cierra
execute unless block 91 -60 -100 voltaje_defensa:porton_blindado[fase=cerrado] run say FALLO el portón se cierra
execute if block -101 -60 99 voltaje_defensa:base_canon[pieza=9] run say OK las bases se sueltan
execute unless block -101 -60 99 voltaje_defensa:base_canon[pieza=9] run say FALLO las bases se sueltan
setblock 58 -60 -100 air
setblock 80 -60 -40 air
setblock 50 -60 0 air
setblock 0 -60 0 air
setblock 0 -60 -100 air
setblock 30 -60 -100 air
setblock -110 -60 -110 air
schedule function prueba:nuevo_limpio 2s
