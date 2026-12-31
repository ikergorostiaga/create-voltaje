# --- Voltaje: Espacio 0.8: Venus. El cohete que llega a la ciudad, la ciudad, el calor, la góndola, el globo y el coloso
execute in overworld run fill 365 -60 345 367 -60 347 voltaje:suelo_plataforma
execute in overworld run setblock 366 -60 346 voltaje:plataforma_lanzamiento
summon voltaje_espacio:cohete_marciano 366.5 -59 346.5 {Tags:["luna","cven"],Gasolina:30000,Destino:6,Passengers:[{id:"minecraft:villager",NoAI:1b,Tags:["luna","cven"]}]}
voltaje_espacio venus preparar
schedule function prueba:venus_sale 1s
schedule function prueba:venus_mirar 34s
schedule function prueba:venus_fin 66s
