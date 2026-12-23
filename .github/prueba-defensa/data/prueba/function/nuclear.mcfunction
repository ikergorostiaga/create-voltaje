kill @e[type=!player]
summon villager 25 -60 0 {NoAI:1b,Tags:["nuclear"]}
setblock 0 -61 10 voltaje_defensa:muro_blindado
summon voltaje_defensa:explosion_misil 0 -60 0 {Tipo:2,Rompe:1b}
schedule function prueba:nuclear_fin 8s
