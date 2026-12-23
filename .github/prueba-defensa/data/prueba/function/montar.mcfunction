# --- torretas, cada una con su enemigo quieto (NoAI)
setblock -100 -60 0 voltaje_defensa:torreta_ametralladora
data merge block -100 -60 0 {Energy:40000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:16}]}}
summon zombie -94 -60 0 {NoAI:1b,Tags:["ametralladora"]}
setblock -60 -60 0 voltaje_defensa:torreta_lanzallamas
data merge block -60 -60 0 {Energy:40000,Combustible:{Fluid:{id:"voltaje:gasolina",amount:4000}}}
summon zombie -56 -60 0 {NoAI:1b,Tags:["lanzallamas"]}
setblock -60 -60 60 voltaje_defensa:torreta_criogenica
data merge block -60 -60 60 {Energy:60000}
summon zombie -52 -60 60 {NoAI:1b,Tags:["criogenica"]}
setblock 0 -60 -100 voltaje_defensa:torreta_mortero
data merge block 0 -60 -100 {Energy:80000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:proyectil_mortero",count:16}]}}
summon zombie 12 -60 -100 {NoAI:1b,Tags:["mortero"]}
setblock 100 -60 100 voltaje_defensa:torreta_antiaerea
data merge block 100 -60 100 {Energy:100000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:misil",count:16}]}}
summon phantom 100 -50 85 {NoAI:1b,Tags:["antiaerea"]}
# --- un animal al lado no recibe nada
summon cow -97 -60 2 {NoAI:1b,Tags:["vaca"]}
# --- barreras: el enemigo, encerrado encima
fill 59 -60 59 61 -57 61 glass
fill 60 -60 60 60 -58 60 air
setblock 60 -60 60 voltaje_defensa:alambrada_electrica
data merge block 60 -60 60 {Energy:4000}
fill 69 -60 59 71 -57 61 glass
fill 70 -60 60 70 -58 60 air
setblock 70 -60 60 voltaje_defensa:mina_explosiva
fill 79 -60 59 81 -57 61 glass
fill 80 -60 60 80 -58 60 air
setblock 80 -60 60 voltaje_defensa:mina_electrica
data merge block 80 -60 60 {Energy:4000}
fill 89 -60 59 91 -57 61 glass
fill 90 -60 60 90 -58 60 air
setblock 90 -60 60 voltaje_defensa:mina_humo
schedule function prueba:enjaular 1s
setblock 60 -60 100 voltaje_defensa:muro_blindado
summon tnt 62 -60 100 {fuse:2}
# --- máquinas
setblock 60 -60 80 voltaje_defensa:fabrica_municion
data merge block 60 -60 80 {Energy:100000,Items:{Size:6,Items:[{Slot:0,id:"minecraft:iron_ingot",count:8},{Slot:1,id:"minecraft:gunpowder",count:8}]}}
setblock 61 -60 80 chest
setblock 60 -60 90 voltaje_defensa:radar_base
data merge block 60 -60 90 {Energy:20000}
setblock 61 -60 90 redstone_lamp
setblock -90 -60 0 voltaje_defensa:centro_mando
data merge block -90 -60 0 {Energy:20000}
setblock -89 -60 0 redstone_lamp
setblock -90 -60 6 voltaje_defensa:torreta_criogenica
summon voltaje_defensa:coloso_asedio -100 -60 100 {Tags:["coloso"]}
schedule function prueba:comprobar 12s
