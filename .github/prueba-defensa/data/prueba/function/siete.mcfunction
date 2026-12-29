# --- el mar (0.6.0): un estanque grande encima del suelo, de 150 por 70 y 4 de hondo
time set midnight
fill -75 -60 25 0 -57 95 stone
fill 1 -60 25 75 -57 95 stone
fill -74 -60 26 0 -57 94 water
fill 1 -60 26 74 -57 94 water
# el barco de guerra navega hacia el sur, con un zombi a tiro de sus antiaéreos
summon voltaje_defensa:barco_guerra -50 -57 50 {Energia:1500000,Balas:600,Pesada:20,Gas:1f,Tags:["siete_barco"]}
summon voltaje_defensa:barco_guerra 60 -40 80 {Energia:1500000,Tags:["siete_cae"]}
setblock -30 -57 50 stone
setblock -30 -56 50 stone
summon zombie -30 -55 50 {NoAI:1b,PersistenceRequired:1b,Tags:["siete_zombi"],ArmorItems:[{},{},{},{id:"minecraft:iron_helmet",count:1}],Health:20f}
# la balandra y un robot en la orilla
summon voltaje_defensa:balandra_pirata 20 -57 60 {PersistenceRequired:1b,Tags:["siete_balandra"]}
setblock 40 -57 60 stone
summon voltaje_defensa:soldado_robot 40.5 -56 60.5 {NoAI:1b,Tags:["siete_robot"]}
# un galeón malherido, con otro robot a tiro: sale su capitán
setblock 14 -57 92 stone
summon voltaje_defensa:soldado_robot 14.5 -56 92.5 {NoAI:1b,Tags:["siete_blanco"]}
summon voltaje_defensa:galeon_pirata -10 -57 80 {PersistenceRequired:1b,Health:200f,Tags:["siete_galeon"]}
schedule function prueba:siete_mirar 16s
