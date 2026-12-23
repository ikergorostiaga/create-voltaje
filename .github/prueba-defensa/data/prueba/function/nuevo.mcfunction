# --- lo nuevo de la 0.2.0, cada cosa en su sitio
# francotiradora, en un pasillo para que solo vea lo suyo
fill -112 -60 -111 -58 -56 -111 stone
fill -112 -60 -109 -58 -56 -109 stone
setblock -110 -60 -110 voltaje_defensa:torreta_francotiradora
data merge block -110 -60 -110 {Energy:100000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:bala_perforante",count:16}]}}
summon zombie -72 -60 -110 {NoAI:1b,Tags:["franco"],ArmorItems:[{id:"minecraft:diamond_boots"},{id:"minecraft:diamond_leggings"},{id:"minecraft:diamond_chestplate"},{id:"minecraft:diamond_helmet"}]}
summon voltaje_defensa:escudero -74 -60 -110 {NoAI:1b,Tags:["franco_esc"]}
# cañón pesado
fill -101 -60 99 -99 -60 101 voltaje_defensa:base_canon
setblock -100 -59 100 voltaje_defensa:canon_pesado
data merge block -100 -59 100 {Energy:400000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:obus",count:16}]}}
summon zombie -70 -60 100 {NoAI:1b,Tags:["canon"]}
summon cow -70 -60 102 {NoAI:1b,Tags:["canon_vaca"]}
# sónica: el zombi no anda, así que si se mueve es por la onda
setblock 0 -60 -100 voltaje_defensa:torreta_sonica
data merge block 0 -60 -100 {Energy:60000}
summon zombie 3 -60 -100 {Tags:["sonica"],attributes:[{id:"minecraft:generic.movement_speed",base:0},{id:"minecraft:generic.max_health",base:200}],Health:200f}
# reparadora
setblock 30 -60 -100 voltaje_defensa:torreta_reparadora
data merge block 30 -60 -100 {Energy:60000}
setblock 34 -60 -100 voltaje_defensa:muro_blindado[grietas=3]
summon iron_golem 30 -60 -96 {NoAI:1b,Health:96f,Tags:["golem"]}
# muro de energía: un pasillo cerrado con el campo en medio
fill 57 -60 -104 63 -56 -96 glass hollow
fill 57 -61 -104 63 -61 -96 stone
fill 58 -60 -103 62 -57 -97 air
setblock 58 -60 -100 voltaje_defensa:poste_energia
setblock 58 -59 -100 voltaje_defensa:poste_energia
setblock 62 -60 -100 voltaje_defensa:poste_energia
setblock 62 -59 -100 voltaje_defensa:poste_energia
data merge block 58 -60 -100 {Energy:40000}
summon villager 60 -60 -98 {NoAI:1b,Tags:["aldeano"]}
summon zombie 60 -60 -102 {Tags:["campo"],attributes:[{id:"minecraft:generic.max_health",base:200}],Health:200f}
# portón de 3x3
fill 90 -60 -100 92 -58 -100 voltaje_defensa:porton_blindado
# otro a medio hacer, con la señal ya puesta
setblock 98 -60 -100 voltaje_defensa:porton_blindado
setblock 97 -60 -100 redstone_block
# pinchos
setblock 0 -61 -50 voltaje_defensa:pinchos_electricos
data merge block 0 -61 -50 {Energy:6000}
fill -1 -60 -51 1 -57 -49 glass
fill 0 -60 -50 0 -58 -50 air
# dron
setblock 80 -60 -40 voltaje_defensa:hangar_dron
data merge block 80 -60 -40 {Energy:100000}
summon zombie 90 -60 -40 {NoAI:1b,Tags:["dron"]}
# señuelo
setblock 50 -60 0 voltaje_defensa:senuelo
data merge block 50 -60 0 {Energy:50000}
summon zombie 62 -60 0 {Tags:["senuelo"]}
# burbuja del Escudero
setblock 0 -60 0 voltaje_defensa:torreta_ametralladora
data merge block 0 -60 0 {Energy:40000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:16}]}}
summon zombie 8 -60 0 {NoAI:1b,Tags:["protegido"]}
summon voltaje_defensa:escudero 9 -60 1 {NoAI:1b,Tags:["escudero"]}
# rayo orbital
summon voltaje_defensa:rayo_orbital 60 -60 60
summon zombie 64 -60 60 {NoAI:1b,Tags:["orbital"]}
summon cow 60 -60 62 {NoAI:1b,Tags:["orbital_vaca"]}
setblock 60 -61 63 voltaje_defensa:muro_blindado
summon voltaje_defensa:rayo_orbital 30 -60 60 {SinRomper:1b}
schedule function prueba:nuevo_pronto 3s
schedule function prueba:nuevo_mirar 18s
