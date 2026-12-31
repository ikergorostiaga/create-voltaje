execute if entity @e[type=item,nbt={Item:{id:"voltaje_defensa:mejora_dano"}}] run say OK botín del Coloso
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_defensa:mejora_dano"}}] run say FALLO botín del Coloso

kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -100 -60 -100 -90 -60 6 air
setblock 0 -60 -100 air
setblock 0 -60 0 voltaje_defensa:nucleo_base
data merge block 0 -60 0 {Energy:100000,Vida:200}
setblock -4 -60 -4 voltaje_defensa:torreta_ametralladora
data merge block -4 -60 -4 {Energy:40000,MejDano:2,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:64}]}}
setblock -4 -60 4 voltaje_defensa:torreta_ametralladora
data merge block -4 -60 4 {Energy:40000,MejDano:2,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:64}]}}
setblock 4 -60 -4 voltaje_defensa:torreta_ametralladora
data merge block 4 -60 -4 {Energy:40000,MejDano:2,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:64}]}}
setblock 4 -60 4 voltaje_defensa:torreta_ametralladora
data merge block 4 -60 4 {Energy:40000,MejDano:2,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:64}]}}

setblock 0 -60 1 redstone_block
schedule function prueba:oleada_empezada 6s
