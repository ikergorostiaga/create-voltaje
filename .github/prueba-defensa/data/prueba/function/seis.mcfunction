# --- la invasión ovni (0.5.0)
time set midnight
# un caza contra un robot
summon voltaje_defensa:ovni -60 -50 -70 {Tipo:0,Tropa:0,PersistenceRequired:1b,Tags:["seis_caza"]}
summon voltaje_defensa:soldado_robot -60 -60 -60 {NoAI:1b,Tags:["seis_robot"]}
# un abductor con un cerdo cerca, y otro que viene con marcianos
summon voltaje_defensa:ovni 40 -50 -70 {Tipo:1,Tropa:0,PersistenceRequired:1b,Tags:["seis_abductor"]}
summon pig 44 -60 -70 {Tags:["seis_cerdo"]}
summon voltaje_defensa:ovni -60 -50 60 {Tipo:1,Tropa:4,PersistenceRequired:1b,Tags:["seis_tropa"]}
# el platillo se carga en la estación, y sin piloto baja despacio
setblock 90 -60 60 voltaje_defensa:estacion_blindada
data merge block 90 -60 60 {Energy:200000}
summon voltaje_defensa:platillo 90.5 -59.6 60.5 {Energia:0,Tags:["seis_platillo"]}
summon voltaje_defensa:platillo 90 -45 95 {Energia:500000,Tags:["seis_cae"]}
# un transmisor sin núcleo cerca no gasta nada
setblock -100 -60 100 voltaje_defensa:transmisor
data merge block -100 -60 100 {Energy:200000}
setblock -100 -60 101 redstone_block
schedule function prueba:seis_pronto 2s
schedule function prueba:seis_mirar 14s
schedule function prueba:seis_caen 19s
