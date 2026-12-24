execute unless entity @e[tag=seis_debajo,nbt={Health:40f}] run say OK la nave nodriza ataca
execute if entity @e[tag=seis_debajo,nbt={Health:40f}] run say FALLO la nave nodriza ataca
damage @e[tag=seis_nodriza,limit=1] 600 generic
execute if entity @e[tag=seis_nodriza,nbt={Generadores:14,Health:650f}] run say OK el escudo de la nodriza para el golpe y pierde un generador
execute unless entity @e[tag=seis_nodriza,nbt={Generadores:14,Health:650f}] run say FALLO el escudo de la nodriza para el golpe y pierde un generador
damage @e[tag=seis_nodriza,limit=1] 600 generic
damage @e[tag=seis_nodriza,limit=1] 600 generic
damage @e[tag=seis_nodriza,limit=1] 600 generic
execute if entity @e[tag=seis_nodriza,nbt={Generadores:0,Estado:5}] run say OK sin generadores la nodriza se queda aturdida
execute unless entity @e[tag=seis_nodriza,nbt={Generadores:0,Estado:5}] run say FALLO sin generadores la nodriza se queda aturdida
data get entity @e[tag=seis_nodriza,limit=1] Health
damage @e[tag=seis_nodriza,limit=1] 1200 generic
schedule function prueba:seis_llamada 9s
