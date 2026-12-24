kill @e[type=!player]
setblock 0 -60 0 voltaje_defensa:torreta_ametralladora
setblock 3 -60 0 voltaje_defensa:torreta_lanzallamas
setblock 6 -60 0 voltaje_defensa:torreta_mortero
setblock 9 -60 0 voltaje_defensa:torreta_criogenica
setblock 12 -60 0 voltaje_defensa:torreta_antiaerea
setblock 15 -60 0 voltaje_defensa:nucleo_base
setblock 18 -60 0 voltaje_defensa:radar_base
setblock 21 -60 0 voltaje_defensa:centro_mando
setblock 24 -60 0 voltaje_defensa:fabrica_municion
fill 0 -60 20 1 -58 20 voltaje_defensa:muro_blindado[grietas=0]
fill 2 -60 20 3 -58 20 voltaje_defensa:muro_blindado[grietas=1]
fill 4 -60 20 5 -58 20 voltaje_defensa:muro_blindado[grietas=2]
fill 6 -60 20 7 -58 20 voltaje_defensa:muro_blindado[grietas=3]
setblock 9 -60 20 voltaje_defensa:puerta_blindada[facing=south,half=lower,open=false]
setblock 9 -59 20 voltaje_defensa:puerta_blindada[facing=south,half=upper,open=false]
setblock 11 -60 20 voltaje_defensa:puerta_blindada[facing=south,half=lower,open=true]
setblock 11 -59 20 voltaje_defensa:puerta_blindada[facing=south,half=upper,open=true]
fill 13 -60 20 17 -60 20 voltaje_defensa:alambrada_electrica
setblock 19 -60 20 voltaje_defensa:mina_explosiva
setblock 21 -60 20 voltaje_defensa:mina_electrica
setblock 23 -60 20 voltaje_defensa:mina_humo
setblock 60 -60 0 voltaje_defensa:torreta_ametralladora
summon zombie 60 -60 -9 {attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f,NoAI:1b,Rotation:[0f,0f]}
setblock 64 -60 0 voltaje_defensa:torreta_lanzallamas
summon zombie 64 -60 -6 {attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f,NoAI:1b,Rotation:[0f,0f]}
setblock 68 -60 0 voltaje_defensa:torreta_criogenica
summon zombie 68 -60 -9 {attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f,NoAI:1b,Rotation:[0f,0f]}
setblock 72 -60 0 voltaje_defensa:torreta_antiaerea
summon phantom 72 -52 -14 {attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f,NoAI:1b,Rotation:[0f,0f]}
setblock 76 -60 0 voltaje_defensa:torreta_mortero
summon zombie 76 -60 -14 {attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f,NoAI:1b,Rotation:[0f,0f]}
summon voltaje_defensa:coloso_asedio 40 -60 20 {NoAI:1b,Rotation:[0f,0f]}
summon voltaje_defensa:coloso_asedio 46 -60 20 {NoAI:1b,Rotation:[150f,0f]}
setblock -30 -60 0 voltaje_defensa:nucleo_base
data merge block -30 -60 0 {Energy:60000,Vida:120,Oleada:3}
# --- 0.2.0: la fila de lo nuevo
setblock 0 -60 60 voltaje_defensa:torreta_francotiradora
setblock 3 -60 60 voltaje_defensa:torreta_sonica
setblock 6 -60 60 voltaje_defensa:torreta_reparadora
setblock 9 -60 60 voltaje_defensa:torreta_tripulada
data merge block 0 -60 60 {Energy:100000,Encendida:0b,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:bala_perforante",count:12}]}}
data merge block 9 -60 60 {Energy:60000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:64}]}}
setblock 12 -60 60 voltaje_defensa:hangar_dron
setblock 15 -60 60 voltaje_defensa:senuelo
fill 17 -61 60 19 -61 60 voltaje_defensa:pinchos_electricos
summon husk 18.5 -60 60.5 {Tags:["pincho"],Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000},{id:"minecraft:generic.movement_speed",base:0}],Health:1000f}
fill 21 -60 60 21 -58 60 voltaje_defensa:poste_energia
fill 26 -60 60 26 -58 60 voltaje_defensa:poste_energia
fill 28 -60 60 28 -57 60 voltaje_defensa:muro_blindado
fill 29 -60 60 31 -58 60 voltaje_defensa:porton_blindado
fill 32 -60 60 32 -57 60 voltaje_defensa:muro_blindado
fill 29 -57 60 31 -57 60 voltaje_defensa:muro_blindado
fill 34 -60 60 34 -57 60 voltaje_defensa:muro_blindado
fill 35 -60 60 38 -58 60 voltaje_defensa:porton_blindado
fill 39 -60 60 39 -57 60 voltaje_defensa:muro_blindado
setblock 36 -57 60 redstone_block
fill 43 -60 59 45 -60 61 voltaje_defensa:base_canon
setblock 44 -59 60 voltaje_defensa:canon_pesado
data merge block 44 -59 60 {Energy:400000,Encendida:0b,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:obus",count:12}]}}
setblock 47 -60 61 voltaje_defensa:base_canon
summon voltaje_defensa:taladrador 52 -60 60 {NoAI:1b,Rotation:[25f,0f]}
summon voltaje_defensa:escudero 57 -60 60 {NoAI:1b,Rotation:[0f,0f],Tags:["escudero"],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
setblock 57 -60 50 voltaje_defensa:torreta_ametralladora
summon voltaje_defensa:dirigible 72 -52 58 {NoAI:1b,Rotation:[50f,0f]}
# --- disparando
setblock -40 -60 60 voltaje_defensa:torreta_francotiradora
summon husk -40 -60 48 {NoAI:1b,Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
setblock -34 -60 60 voltaje_defensa:torreta_sonica
summon husk -34 -60 54 {NoAI:1b,Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
setblock -28 -60 60 voltaje_defensa:torreta_reparadora
fill -29 -60 54 -27 -59 54 voltaje_defensa:muro_blindado[grietas=3]
fill -19 -60 59 -17 -60 61 voltaje_defensa:base_canon
setblock -18 -59 60 voltaje_defensa:canon_pesado
summon husk -18 -60 42 {NoAI:1b,Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
function escena:recargar
function escena:montar_tres
function escena:montar_cuatro
function escena:montar_veinte
function escena:montar_veintiuno
function escena:montar_seis
say MONTADO
