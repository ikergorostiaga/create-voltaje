kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill 10 -60 -2 14 -58 2 air
summon villager 12 -60 0 {NoAI:1b,Tags:["nuclear"]}
setblock 0 -61 10 voltaje_defensa:muro_blindado
summon voltaje_defensa:explosion_misil 0 -60 0 {Tipo:2,Rompe:1b}
schedule function prueba:nuclear_fin 8s
