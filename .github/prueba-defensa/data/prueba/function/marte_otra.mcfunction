execute in overworld run data modify storage prueba:t va set from block 312 -60 310 Destino
execute in voltaje_espacio:marte store success score #otra prueba run data modify storage prueba:t va set from block 40 291 42 Id
execute if data storage prueba:t va if score #otra prueba matches 0 run say OK la torre encuentra a la que sustituye a la de su destino
execute unless score #otra prueba matches 0 run say FALLO la torre encuentra a la que sustituye a la de su destino
execute in overworld run setblock 312 -58 310 air destroy
schedule function prueba:marte_fin 1s
