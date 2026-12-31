execute if entity @e[type=voltaje_defensa:gusano_acero] run say OK viene el Gusano de acero
execute unless entity @e[type=voltaje_defensa:gusano_acero] run say FALLO viene el Gusano de acero
execute store result score total prueba run data get block -40 -60 0 Total
execute if score total prueba matches 40.. run say OK en Pesadilla vienen más
execute unless score total prueba matches 40.. run say FALLO en Pesadilla vienen más
data get block -40 -60 0 Total
# que el núcleo aguante para ver saltar al Gusano
data merge block -40 -60 0 {Vida:200}
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player,type=!voltaje_defensa:gusano_acero]
