execute in voltaje_espacio:luna if block 0 222 42 voltaje_espacio:compuerta_esclusa[open=true] if block 7 222 42 voltaje_espacio:compuerta_esclusa[open=true] run scoreboard players set #ambas prueba 1
execute in voltaje_espacio:luna if block 0 222 42 voltaje_espacio:compuerta_esclusa[open=true] run scoreboard players add #una prueba 1
execute in voltaje_espacio:luna if block 7 222 42 voltaje_espacio:compuerta_esclusa[open=true] run scoreboard players add #otra prueba 1
schedule function prueba:base_cuenta 1t
