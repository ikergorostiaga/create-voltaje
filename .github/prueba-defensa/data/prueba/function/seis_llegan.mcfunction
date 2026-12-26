execute if data block 0 -60 0 {EnCurso:1b,Noche:4} run say OK el transmisor empieza la invasión ovni
execute unless data block 0 -60 0 {EnCurso:1b,Noche:4} run say FALLO el transmisor empieza la invasión ovni
execute if data block 14 -60 0 {Energy:100000} run say OK la llamada gasta 100.000 FE
execute unless data block 14 -60 0 {Energy:100000} run say FALLO la llamada gasta 100.000 FE
execute if entity @e[type=voltaje_defensa:nave_nodriza] run say OK con la llamada viene la nave nodriza
execute unless entity @e[type=voltaje_defensa:nave_nodriza] run say FALLO con la llamada viene la nave nodriza
# (en la oleada 1 vienen pocos y al azar: pueden ser todos marcianos de a pie)
tag @e[type=voltaje_defensa:ovni] add seis_vienen
tag @e[type=voltaje_defensa:marciano] add seis_vienen
execute if entity @e[tag=seis_vienen] run say OK con la llamada vienen ovnis o marcianos
execute unless entity @e[tag=seis_vienen] run say FALLO con la llamada vienen ovnis o marcianos
data get block 0 -60 0
function prueba:seis_mata
schedule function prueba:seis_mata 3s append
schedule function prueba:seis_mata 6s append
schedule function prueba:seis_mata 9s append
schedule function prueba:seis_mata 12s append
schedule function prueba:seis_fin 20s
