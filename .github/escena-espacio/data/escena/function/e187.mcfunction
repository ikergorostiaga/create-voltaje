clear @a
tp @a 4 -60 5.5 180 20
item replace entity @a hotbar.0 with voltaje_espacio:rover[voltaje:energia=200000]
item replace entity @a hotbar.1 with voltaje_espacio:propulsores_espaciales
item replace entity @a hotbar.2 with voltaje_espacio:compuerta_esclusa
item replace entity @a hotbar.3 with voltaje_espacio:huerto_espacial
item replace entity @a hotbar.4 with voltaje_espacio:mochila_espacial[voltaje_espacio:propulsores=true,voltaje_espacio:oxigeno=640,voltaje:energia=300000]
say ESCENA 187
schedule function escena:fin 16s
