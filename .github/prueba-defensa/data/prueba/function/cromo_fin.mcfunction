execute unless entity @e[tag=c2,nbt={DeathTime:0s}] run say OK el segundo corazón no vale dos veces seguidas
execute if entity @e[tag=c2,nbt={DeathTime:0s}] run say FALLO el segundo corazón no vale dos veces seguidas
execute if block 34 -60 9 air run say OK al romper los pies del sillón se quita la cabecera
execute unless block 34 -60 9 air run say FALLO al romper los pies del sillón se quita la cabecera
execute if entity @e[type=item,nbt={Item:{id:"voltaje_cromo:sillon_operaciones",count:1}}] run say OK y suelta un sillón
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_cromo:sillon_operaciones",count:1}}] run say FALLO y suelta un sillón
execute store result score cr prueba if entity @e[type=item,nbt={Item:{id:"voltaje_cromo:sillon_operaciones"}}]
execute if score cr prueba matches 1 run say OK solo uno
execute unless score cr prueba matches 1 run say FALLO solo uno
execute unless entity @e[type=voltaje_cromo:asiento_sillon] run say OK el paciente se levanta
execute if entity @e[type=voltaje_cromo:asiento_sillon] run say FALLO el paciente se levanta
execute if entity @e[tag=c3,nbt={Health:20.0f}] run say OK con los pulmones sintéticos no se ahoga
execute unless entity @e[tag=c3,nbt={Health:20.0f}] run say FALLO con los pulmones sintéticos no se ahoga
execute unless entity @e[tag=c4,nbt={Health:20.0f,DeathTime:0s}] run say OK y sin ellos, sí
execute if entity @e[tag=c4,nbt={Health:20.0f,DeathTime:0s}] run say FALLO y sin ellos, sí
execute unless entity @e[tag=c8b,nbt={Health:20.0f,DeathTime:0s}] run say OK cuando se acaba el camuflaje, el gólem lo ataca
execute if entity @e[tag=c8b,nbt={Health:20.0f,DeathTime:0s}] run say FALLO cuando se acaba el camuflaje, el gólem lo ataca
fill -12 -60 -6 40 -40 14 air
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
schedule function prueba:cromo_armas 1s
