execute if data entity @e[tag=d4,limit=1] "neoforge:attachments"."voltaje_cromo:cuerpo" run say OK los brazos de gorila siguen puestos
execute unless data entity @e[tag=d4,limit=1] "neoforge:attachments"."voltaje_cromo:cuerpo" run say FALLO los brazos de gorila siguen puestos
execute positioned 24.5 -60 0.5 if entity @e[tag=d4a,distance=..4] run say OK tiene agarrado al zombi
execute positioned 24.5 -60 0.5 unless entity @e[tag=d4a,distance=..4] run say FALLO tiene agarrado al zombi
voltaje_cromo usar @e[tag=d4,limit=1] especial
execute unless entity @e[tag=d5a,nbt={Health:20.0f}] run say OK las cuchillas cazan al que pillan
execute if entity @e[tag=d5a,nbt={Health:20.0f}] run say FALLO las cuchillas cazan al que pillan
schedule function prueba:cromo_armas_mirar 3s
