kill @e[type=!player]
fill -1 -60 -1 1 -60 1 voltaje:suelo_plataforma
setblock 0 -60 0 voltaje:plataforma_lanzamiento
data merge block 0 -60 0 {Gasolina:{Fluid:{id:"voltaje:gasolina",amount:14000}}}
summon voltaje_espacio:cohete_lunar 0.5 -59 0.5 {Tags:["cohete"],Rotation:[180f,0f],Gasolina:12000}
summon voltaje_espacio:cohete_lunar 40.5 -60 0.5 {Tags:["fuera"],Rotation:[180f,0f],Gasolina:12000,Passengers:[{id:"minecraft:villager",NoAI:1b}]}
# los bloques, a la luz del día
setblock -30 -60 -20 voltaje_espacio:regolito
setblock -28 -60 -20 voltaje_espacio:regolito_oscuro
setblock -26 -60 -20 voltaje_espacio:piedra_lunar
setblock -24 -60 -20 voltaje_espacio:ladrillos_lunares
setblock -22 -60 -20 voltaje_espacio:hielo_lunar
setblock -20 -60 -20 voltaje_espacio:mena_titanio
setblock -18 -60 -20 voltaje_espacio:mena_hierro_lunar
setblock -30 -58 -20 voltaje_espacio:mena_litio_lunar
setblock -28 -58 -20 voltaje_espacio:roca_helio
setblock -26 -58 -20 voltaje_espacio:roca_meteorito
setblock -24 -58 -20 voltaje_espacio:bloque_titanio
setblock -22 -58 -20 voltaje_espacio:panel_base
setblock -20 -58 -20 voltaje_espacio:luz_base
setblock -18 -58 -20 voltaje_espacio:cristal_base
setblock -30 -56 -20 voltaje_espacio:cristal_helio[facing=south]
setblock -28 -56 -20 voltaje_espacio:generador_oxigeno
setblock -26 -56 -20 voltaje_espacio:generador_gravedad
setblock -24 -56 -20 voltaje_espacio:generador_helio
# gravedad cero
setblock -30 -60 20 voltaje_espacio:generador_gravedad
data merge block -30 -60 20 {Energia:200000,Modo:2,Radio:7}
# la Luna
execute in voltaje_espacio:luna positioned 40 0 40 positioned over motion_blocking run function escena:maquinas
execute in voltaje_espacio:luna run place structure voltaje_espacio:base_lunar -40 0 40
execute in voltaje_espacio:luna run place feature voltaje_espacio:geoda_helio 60 40 -40
execute in voltaje_espacio:luna positioned 10 0 -60 positioned over motion_blocking run function escena:sala
execute in voltaje_espacio:luna positioned 50 0 -56 positioned over motion_blocking run function escena:base3
execute in voltaje_espacio:luna positioned 60 0 20 positioned over motion_blocking run function escena:rover
function escena:montar4
schedule function escena:montado 8s
