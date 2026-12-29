execute if data block 0 -60 0 {EnCurso:1b,Noche:5} run say OK empieza la noche pirata
execute unless data block 0 -60 0 {EnCurso:1b,Noche:5} run say FALLO empieza la noche pirata
execute if entity @e[type=voltaje_defensa:balandra_pirata] run say OK en la noche pirata llegan balandras
execute unless entity @e[type=voltaje_defensa:balandra_pirata] run say FALLO en la noche pirata llegan balandras
execute if entity @e[type=voltaje_defensa:galeon_pirata] run say OK en la oleada 8 llega el galeón
execute unless entity @e[type=voltaje_defensa:galeon_pirata] run say FALLO en la oleada 8 llega el galeón
execute if entity @e[type=voltaje_defensa:pirata] run say OK los barcos lanzan a los piratas de la oleada
execute unless entity @e[type=voltaje_defensa:pirata] run say FALLO los barcos lanzan a los piratas de la oleada
execute if data block 0 -60 -100 {Noche:0} run say OK sin mar cerca no hay noche pirata
execute unless data block 0 -60 -100 {Noche:0} run say FALLO sin mar cerca no hay noche pirata
execute unless data block 0 -60 0 {Vida:3000} run say OK los piratas le hacen daño al núcleo
execute if data block 0 -60 0 {Vida:3000} run say FALLO los piratas le hacen daño al núcleo
setblock 0 -60 -100 air
data merge block 0 -60 0 {Vida:3000}
function prueba:siete_mata
schedule function prueba:siete_mata 3s append
schedule function prueba:siete_mata 6s append
schedule function prueba:siete_mata 9s append
schedule function prueba:siete_mata 12s append
schedule function prueba:siete_mata 15s append
schedule function prueba:siete_mata 18s append
schedule function prueba:siete_fin 28s
