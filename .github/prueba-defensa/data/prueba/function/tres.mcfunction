# --- lo nuevo de la 0.3.0
fill -112 -60 -112 111 -60 -100 air
fill -110 -60 -110 -60 -56 -90 air
# granadas: cada una encima de su zombi
summon zombie -90 -60 -60 {NoAI:1b,Tags:["g_explosiva"]}
summon cow -90 -60 -58 {NoAI:1b,Tags:["g_vaca"]}
summon voltaje_defensa:granada -90 -57.5 -60 {Tipo:0}
summon zombie -70 -60 -60 {NoAI:1b,Tags:["g_congelante"]}
summon voltaje_defensa:granada -70 -57.5 -60 {Tipo:1}
summon zombie -50 -60 -60 {NoAI:1b,Tags:["g_electrica"]}
summon voltaje_defensa:granada -50 -57.5 -60 {Tipo:2}
summon zombie -26 -60 -60 {Tags:["g_gravedad"],attributes:[{id:"minecraft:generic.movement_speed",base:0}]}
summon zombie -34 -60 -60 {Tags:["g_gravedad"],attributes:[{id:"minecraft:generic.movement_speed",base:0}]}
summon voltaje_defensa:granada -30 -59 -60 {Tipo:3}
# cuartel: tiene que montar un soldado, y el soldado acabar con el zombi
setblock -80 -60 0 voltaje_defensa:cuartel_robots
data merge block -80 -60 0 {Energy:200000,Energia:200000,Items:{Size:2,Items:[{Slot:0,id:"voltaje:lingote_acero",count:16},{Slot:1,id:"voltaje:circuito",count:4}]}}
summon zombie -80 -60 -10 {NoAI:1b,Tags:["cuartel"]}
# torreta para trenes, en el suelo
setblock -50 -60 -30 voltaje_defensa:torreta_tren
data merge block -50 -60 -30 {Energy:40000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:16}]}}
summon zombie -44 -60 -30 {NoAI:1b,Tags:["tren"]}
# y montada en algo que se mueve: un rodamiento con motor, con las balas en un barril
setblock -10 -60 -30 create:creative_motor[facing=up]
setblock -10 -58 -30 create:linear_chassis[axis=y,sticky_top=true]
setblock -10 -57 -30 barrel{Items:[{Slot:0b,id:"voltaje_defensa:balas",count:16}]}
setblock -10 -56 -30 voltaje_defensa:torreta_tren
setblock -10 -59 -30 create:mechanical_bearing[facing=up]
summon zombie 0 -60 -30 {NoAI:1b,Tags:["tren_andando"]}
# otra igual, pero con las balas dentro de la torreta
setblock 100 -60 -10 create:creative_motor[facing=up]
setblock 100 -58 -10 create:linear_chassis[axis=y,sticky_top=true]
setblock 100 -57 -10 voltaje_defensa:torreta_tren
data merge block 100 -57 -10 {Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:16}]}}
setblock 100 -59 -10 create:mechanical_bearing[facing=up]
summon zombie 100 -60 0 {NoAI:1b,Tags:["tren_dentro"]}
# estación: carga al mecha y arregla el tanque
setblock 30 -60 -30 voltaje_defensa:estacion_blindada
data merge block 30 -60 -30 {Energy:200000}
summon voltaje_defensa:mecha 30.5 -59.6 -29.5 {Energia:0,Vida:100,Tags:["mecha"]}
summon voltaje_defensa:tanque 60 -60 -30 {Energia:0,Tags:["tanque"]}
# cámara y monitor
setblock -80 -60 32 stone
setblock -80 -59 32 stone
setblock -80 -59 31 voltaje_defensa:camara_vigilancia[facing=north]
setblock -76 -60 34 voltaje_defensa:monitor_camaras[facing=north]
data merge block -76 -60 34 {Energy:20000}
setblock -75 -60 34 redstone_lamp
summon zombie -80 -60 26 {NoAI:1b,Tags:["camara"],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
# el saboteador apaga una torreta
setblock 0 -60 30 voltaje_defensa:torreta_antiaerea
data merge block 0 -60 30 {Energy:40000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:misil",count:4}]}}
summon voltaje_defensa:saboteador 10 -60 30 {Tags:["saboteador"]}
# el médico cura
summon zombie 40 -60 40 {NoAI:1b,Health:5f,Tags:["herido"]}
summon voltaje_defensa:medico_asedio 44 -60 40 {Tags:["medico"]}
# rejilla: la torreta dispara a través
fill 76 -60 38 84 -57 42 air
setblock 80 -60 40 voltaje_defensa:torreta_ametralladora
data merge block 80 -60 40 {Energy:40000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:16}]}}
fill 83 -60 36 83 -57 44 voltaje_defensa:rejilla_blindada[north=true,south=true]
summon zombie 86 -60 40 {NoAI:1b,Tags:["rejilla"]}
# búnker contra la dinamita
setblock 80 -60 70 voltaje_defensa:cristal_blindado
setblock 81 -60 70 voltaje_defensa:aspillera
setblock 82 -60 70 voltaje_defensa:trampilla_blindada
summon tnt 81 -60 72 {fuse:20}
# meteorito
summon voltaje_defensa:meteorito 90 -30 -70 {Motion:[0.0,-1.2,0.0]}
# silo de misiles, apuntando a un zombi
fill -80 -60 60 -78 -57 62 voltaje_defensa:carcasa_silo hollow
setblock -79 -57 61 voltaje_defensa:compuerta_silo
setblock -79 -59 60 voltaje_defensa:silo_misiles[facing=north]
data merge block -79 -59 60 {Energia:400000,Cabeza:0,Rompe:1b,Objetivo:[I;30,-61,80],Objetos:{Size:3,Items:[{Slot:0,id:"voltaje_defensa:misil_explosivo",count:2}]}}
summon zombie 36 -60 80 {NoAI:1b,Tags:["silo"]}
summon cow 30 -60 85 {NoAI:1b,Tags:["silo_vaca"]}
setblock 30 -61 84 voltaje_defensa:muro_blindado
schedule function prueba:tres_lanzar 4s
schedule function prueba:tres_granadas 8s
schedule function prueba:tres_sabotaje 13s
schedule function prueba:tres_mirar 30s
