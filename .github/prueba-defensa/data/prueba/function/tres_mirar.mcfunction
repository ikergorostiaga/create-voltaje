execute if entity @e[type=voltaje_defensa:soldado_robot] run say OK el cuartel monta soldados
execute unless entity @e[type=voltaje_defensa:soldado_robot] run say FALLO el cuartel monta soldados
execute unless entity @e[tag=cuartel] run say OK el soldado acaba con el zombi
execute if entity @e[tag=cuartel] run say FALLO el soldado acaba con el zombi
execute unless entity @e[tag=tren] run say OK la torreta para trenes, en el suelo
execute if entity @e[tag=tren] run say FALLO la torreta para trenes, en el suelo
execute unless block -10 -56 -30 voltaje_defensa:torreta_tren run say OK la torreta para trenes se monta en lo que se mueve
execute if block -10 -56 -30 voltaje_defensa:torreta_tren run say FALLO la torreta para trenes se monta en lo que se mueve
execute unless entity @e[tag=tren_andando] run say OK la torreta para trenes dispara en marcha
execute if entity @e[tag=tren_andando] run say FALLO la torreta para trenes dispara en marcha
execute unless block 100 -57 -10 voltaje_defensa:torreta_tren unless entity @e[tag=tren_dentro] run say OK la torreta para trenes gasta las balas que lleva dentro
execute if entity @e[tag=tren_dentro] run say FALLO la torreta para trenes gasta las balas que lleva dentro
scoreboard players set mecha prueba 0
execute store result score mecha prueba run data get entity @e[tag=mecha,limit=1] Energia
execute if score mecha prueba matches 1000.. run say OK la estación carga el mecha
execute unless score mecha prueba matches 1000.. run say FALLO la estación carga el mecha
execute unless entity @e[tag=mecha,nbt={Vida:100}] run say OK la estación arregla el mecha
execute if entity @e[tag=mecha,nbt={Vida:100}] run say FALLO la estación arregla el mecha
execute if entity @e[tag=tanque] run say OK el tanque existe
execute unless entity @e[tag=tanque] run say FALLO el tanque existe
execute if block -75 -60 34 redstone_lamp[lit=true] run say OK el monitor avisa con redstone
execute unless block -75 -60 34 redstone_lamp[lit=true] run say FALLO el monitor avisa con redstone
execute unless entity @e[tag=herido,nbt={Health:5.0f}] run say OK el Médico cura
execute if entity @e[tag=herido,nbt={Health:5.0f}] run say FALLO el Médico cura
execute unless entity @e[tag=rejilla] run say OK las balas pasan por la rejilla
execute if entity @e[tag=rejilla] run say FALLO las balas pasan por la rejilla
execute if block 80 -60 70 voltaje_defensa:cristal_blindado if block 81 -60 70 voltaje_defensa:aspillera if block 82 -60 70 voltaje_defensa:trampilla_blindada run say OK el búnker aguanta la dinamita
execute unless block 80 -60 70 voltaje_defensa:cristal_blindado run say FALLO el búnker aguanta la dinamita
execute if entity @e[type=item,nbt={Item:{id:"voltaje_defensa:chatarra_asedio"}}] run say OK el meteorito deja chatarra
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_defensa:chatarra_asedio"}}] run say FALLO el meteorito deja chatarra
execute unless entity @e[tag=silo] run say OK el misil del silo llega y acierta
execute if entity @e[tag=silo] run say FALLO el misil del silo llega y acierta
execute if entity @e[tag=silo_vaca] run say OK el misil explosivo no hiere a la vaca
execute unless entity @e[tag=silo_vaca] run say FALLO el misil explosivo no hiere a la vaca
execute if block 30 -61 80 air run say OK el misil abre un cráter
execute unless block 30 -61 80 air run say FALLO el misil abre un cráter
execute if block 30 -61 84 voltaje_defensa:muro_blindado run say OK el muro blindado aguanta el misil
execute unless block 30 -61 84 voltaje_defensa:muro_blindado run say FALLO el muro blindado aguanta el misil
execute if block -79 -57 61 voltaje_defensa:compuerta_silo[abierta=false] run say OK la compuerta del silo se cierra
execute unless block -79 -57 61 voltaje_defensa:compuerta_silo[abierta=false] run say FALLO la compuerta del silo se cierra
execute if data block -79 -59 60 {Energia:300000} run say OK el silo gasta 100.000 FE
execute unless data block -79 -59 60 {Energia:300000} run say FALLO el silo gasta 100.000 FE
execute if block -80 -59 31 voltaje_defensa:camara_vigilancia[activa=true] run say OK la cámara ve al zombi
execute unless block -80 -59 31 voltaje_defensa:camara_vigilancia[activa=true] run say FALLO la cámara ve al zombi
execute if block -76 -60 34 voltaje_defensa:monitor_camaras[activa=true] run say OK el monitor tiene corriente
data get block -76 -60 34
# a romper una pared del silo: se tiene que soltar
setblock -80 -58 62 air
setblock -80 -60 0 air
setblock 80 -60 40 air
setblock 0 -60 30 air
setblock -50 -60 -30 air
setblock -10 -60 -30 air
setblock 100 -60 -10 air
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
schedule function prueba:cuatro 1s
