# --- 0.3.0
setblock 0 -60 -80 voltaje_defensa:cuartel_robots
data merge block 0 -60 -80 {Energy:200000,Items:{Size:2,Items:[{Slot:0,id:"voltaje:lingote_acero",count:16},{Slot:1,id:"voltaje:circuito",count:4}]}}
setblock 4 -60 -80 voltaje_defensa:estacion_blindada
data merge block 4 -60 -80 {Energy:200000}
setblock 8 -60 -80 voltaje_defensa:monitor_camaras[facing=south]
data merge block 8 -60 -80 {Energy:20000}
fill 10 -60 -81 10 -58 -81 voltaje_defensa:muro_blindado
setblock 10 -58 -80 voltaje_defensa:camara_vigilancia[facing=south]
setblock 13 -60 -80 voltaje_defensa:torreta_tren
data merge block 13 -60 -80 {Energy:40000,Encendida:0b}
# bunker
fill 18 -60 -80 20 -58 -80 voltaje_defensa:cristal_blindado
fill 21 -60 -80 21 -58 -80 voltaje_defensa:muro_blindado
setblock 22 -60 -80 voltaje_defensa:muro_blindado
setblock 22 -59 -80 voltaje_defensa:aspillera[facing=south]
setblock 22 -58 -80 voltaje_defensa:muro_blindado
setblock 23 -60 -80 voltaje_defensa:muro_blindado
setblock 23 -59 -80 voltaje_defensa:aspillera[facing=north]
setblock 23 -58 -80 voltaje_defensa:muro_blindado
fill 24 -60 -80 25 -58 -80 voltaje_defensa:rejilla_blindada[east=true,west=true]
setblock 26 -60 -80 voltaje_defensa:trampilla_blindada[half=bottom,open=false,facing=south]
setblock 27 -60 -80 voltaje_defensa:trampilla_blindada[half=bottom,open=true,facing=south]
setblock 26 -58 -80 voltaje_defensa:trampilla_blindada[half=top,open=false,facing=south]
setblock 27 -58 -80 voltaje_defensa:trampilla_blindada[half=top,open=true,facing=north]
# silo
fill 32 -60 -82 34 -57 -80 voltaje_defensa:carcasa_silo hollow
setblock 33 -57 -81 voltaje_defensa:compuerta_silo
setblock 33 -59 -80 voltaje_defensa:silo_misiles[facing=south]
data merge block 33 -59 -80 {Energia:400000,Cabeza:0,Rompe:1b,Objetivo:[I;-20,-61,-120],Objetos:{Size:3,Items:[{Slot:0,id:"voltaje_defensa:misil_explosivo",count:2},{Slot:1,id:"voltaje_defensa:misil_incendiario",count:1},{Slot:2,id:"voltaje_defensa:misil_nuclear",count:1}]}}
setblock 37 -60 -80 voltaje_defensa:carcasa_silo
setblock 39 -60 -80 voltaje_defensa:silo_misiles[facing=south]
setblock 41 -60 -80 voltaje_defensa:compuerta_silo
# vehiculos
summon voltaje_defensa:mecha 48 -60 -80 {Energia:400000,Vida:250,Balas:200,Pesada:16,Rotation:[20f,0f],Tags:["mecha"]}
summon voltaje_defensa:tanque 54 -60 -80 {Energia:600000,Vida:400,Balas:200,Pesada:16,Rotation:[-40f,0f],Tags:["tanque"]}
setblock 60 -60 -80 voltaje_defensa:estacion_blindada
data merge block 60 -60 -80 {Energy:200000}
summon voltaje_defensa:mecha 60.5 -59.6 -79.5 {Energia:0,Vida:100,Rotation:[0f,0f]}
# gente
summon voltaje_defensa:medico_asedio 68 -60 -80 {NoAI:1b,Rotation:[0f,0f]}
summon voltaje_defensa:saboteador 71 -60 -80 {NoAI:1b,Rotation:[0f,0f]}
summon voltaje_defensa:soldado_robot 74 -60 -80 {NoAI:1b,Rotation:[0f,0f]}
summon voltaje_defensa:medico_asedio 77 -60 -80 {NoAI:1b,Rotation:[150f,0f]}
summon voltaje_defensa:saboteador 80 -60 -80 {NoAI:1b,Rotation:[150f,0f]}
