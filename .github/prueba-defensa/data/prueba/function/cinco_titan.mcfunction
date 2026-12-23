execute positioned 55 -60 98 if entity @e[type=item,distance=..30,nbt={Item:{id:"voltaje_defensa:corazon_titan"}}] run say OK el Titán deja su corazón
execute positioned 55 -60 98 unless entity @e[type=item,distance=..30,nbt={Item:{id:"voltaje_defensa:corazon_titan"}}] run say FALLO el Titán deja su corazón
