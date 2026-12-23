# --- los enemigos y las bases de la 0.4.0
fill -60 -60 88 70 -52 108 air
kill @e[type=item]
place template voltaje_defensa:base_enemiga 60 -61 -100
execute store success score base prueba run place structure voltaje_defensa:base_enemiga -90 -61 -90
execute if score base prueba matches 1 run say OK la base enemiga sale en el mundo
execute unless score base prueba matches 1 run say FALLO la base enemiga sale en el mundo
# un paracaidista a 40 bloques de alto: tiene que bajar despacio
summon voltaje_defensa:soldado_asalto -50 -20 95 {Paracaidas:1b,PersistenceRequired:1b,Tags:["para"]}
# un soldado de asalto contra un robot, y un comandante herido que llama a los suyos
summon voltaje_defensa:soldado_asalto -30 -60 90 {PersistenceRequired:1b,Tags:["asalto"]}
summon voltaje_defensa:soldado_robot -30 -60 100 {NoAI:1b,Tags:["asalto_robot"]}
summon voltaje_defensa:comandante -5 -60 90 {PersistenceRequired:1b,Tags:["comandante"]}
summon voltaje_defensa:soldado_robot -5 -60 102 {NoAI:1b,Tags:["comandante_robot"]}
# una torreta enemiga contra un robot, y otra ya tuya contra un zombi
setblock 15 -60 90 voltaje_defensa:torreta_enemiga[activa=false]
summon voltaje_defensa:soldado_robot 15 -60 98 {NoAI:1b,Tags:["torreta_robot"]}
setblock 25 -60 90 voltaje_defensa:torreta_enemiga[activa=true]
summon zombie 25 -60 98 {NoAI:1b,Tags:["torreta_zombi"]}
# y otra que se rompe con una granada
setblock 35 -60 90 voltaje_defensa:torreta_enemiga[activa=false]
data merge block 35 -60 90 {Vida:10f}
summon voltaje_defensa:granada 35 -58.5 90.5 {Tipo:0}
# el Titán, con un robot a sus pies
summon voltaje_defensa:titan 55 -60 98 {PersistenceRequired:1b,Tags:["titan"]}
summon voltaje_defensa:soldado_robot 55 -60 104 {NoAI:1b,Tags:["titan_robot"]}
schedule function prueba:cinco_pronto 2s
schedule function prueba:cinco_mirar 7s
schedule function prueba:cinco_rodillas 8s
schedule function prueba:cinco_titan 9s
schedule function prueba:cinco_fin 14s
