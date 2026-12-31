execute unless entity @e[tag=seis_nodriza] run say OK la nodriza se estrella y desaparece
execute if entity @e[tag=seis_nodriza] run say FALLO la nodriza se estrella y desaparece
execute if entity @e[type=item,nbt={Item:{id:"voltaje_defensa:cerebro_nodriza"}}] run say OK la nodriza deja su cerebro
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_defensa:cerebro_nodriza"}}] run say FALLO la nodriza deja su cerebro
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
# el transmisor llama a la invasión aunque la oleada sea la primera
setblock 0 -60 0 voltaje_defensa:nucleo_base
data merge block 0 -60 0 {Oleada:1,Vida:200,Energy:0,Dificultad:1}
setblock 14 -60 0 voltaje_defensa:transmisor
data merge block 14 -60 0 {Energy:200000}
# (el núcleo tarda un momento en apuntarse)
schedule function prueba:seis_pulsa 2s
schedule function prueba:seis_llegan 14s
