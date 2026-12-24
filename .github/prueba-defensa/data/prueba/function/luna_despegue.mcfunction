execute if entity @e[tag=cohete,nbt={Gasolina:12000}] run say OK el cohete se llena de la plataforma
execute unless entity @e[tag=cohete,nbt={Gasolina:12000}] run say FALLO el cohete se llena de la plataforma
data merge entity @e[tag=cohete,limit=1] {Estado:1,Ticks:0,Base:69269233586117L}
schedule function prueba:luna_sube 12s
schedule function prueba:luna_llega 46s
