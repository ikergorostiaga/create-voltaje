execute if data block 0 -60 0 {EnCurso:1b,Noche:4} run say OK el transmisor empieza la invasión ovni
execute unless data block 0 -60 0 {EnCurso:1b,Noche:4} run say FALLO el transmisor empieza la invasión ovni
execute if data block 14 -60 0 {Energy:100000} run say OK la llamada gasta 100.000 FE
execute unless data block 14 -60 0 {Energy:100000} run say FALLO la llamada gasta 100.000 FE
execute if entity @e[type=voltaje_defensa:nave_nodriza] run say OK con la llamada viene la nave nodriza
execute unless entity @e[type=voltaje_defensa:nave_nodriza] run say FALLO con la llamada viene la nave nodriza
execute if entity @e[type=voltaje_defensa:ovni] run say OK con la llamada vienen ovnis
execute unless entity @e[type=voltaje_defensa:ovni] run say FALLO con la llamada vienen ovnis
data get block 0 -60 0
function prueba:seis_mata
schedule function prueba:seis_mata 3s append
schedule function prueba:seis_mata 6s append
schedule function prueba:seis_mata 9s append
schedule function prueba:seis_mata 12s append
schedule function prueba:seis_fin 20s
