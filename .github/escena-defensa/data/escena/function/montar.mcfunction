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
function escena:recargar
say MONTADO
