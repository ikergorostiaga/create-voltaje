execute if data block 201 -60 202 Items.Items[{id:"minecraft:apple",count:3}] run say OK la tolva mete la comida en la nevera
execute unless data block 201 -60 202 Items.Items[{id:"minecraft:apple",count:3}] run say FALLO la tolva mete la comida en la nevera
execute if data block 200 -60 202 Items[{id:"minecraft:cobblestone",count:3}] run say OK la nevera no coge piedras
execute unless data block 200 -60 202 Items[{id:"minecraft:cobblestone",count:3}] run say FALLO la nevera no coge piedras
execute if block 201 -59 202 voltaje:nevera[activa=true] run say OK la nevera enfría
execute unless block 201 -59 202 voltaje:nevera[activa=true] run say FALLO la nevera enfría
execute if block 206 -60 202 air run say OK la nevera se rompe entera
execute unless block 206 -60 202 air run say FALLO la nevera se rompe entera
execute if entity @e[type=item,x=205,y=-61,z=201,dx=3,dy=3,dz=3,nbt={Item:{id:"voltaje:nevera",count:1}}] run say OK la nevera se suelta una vez
execute unless entity @e[type=item,x=205,y=-61,z=201,dx=3,dy=3,dz=3,nbt={Item:{id:"voltaje:nevera",count:1}}] run say FALLO la nevera se suelta una vez
execute if block 212 -59 202 voltaje:tele[activa=true,arriba=false,abajo=true,izquierda=true,derecha=false] run say OK la tele es una sola pantalla y se enciende entera
execute unless block 212 -59 202 voltaje:tele[activa=true,arriba=false,abajo=true,izquierda=true,derecha=false] run say FALLO la tele es una sola pantalla y se enciende entera
execute if block 202 -60 210 voltaje:equipo_sonido[activa=true] run say OK el equipo de sonido pone el disco
execute unless block 202 -60 210 voltaje:equipo_sonido[activa=true] run say FALLO el equipo de sonido pone el disco
execute if block 222 -60 210 voltaje:altavoz[activa=true] run say OK el altavoz se une solo
execute unless block 222 -60 210 voltaje:altavoz[activa=true] run say FALLO el altavoz se une solo
execute if block 200 -57 230 voltaje:tubo_viaje[forma=y,up=true,down=true] run say OK los tubos se unen rectos
execute unless block 200 -57 230 voltaje:tubo_viaje[forma=y,up=true,down=true] run say FALLO los tubos se unen rectos
execute if block 200 -56 230 voltaje:tubo_viaje[forma=nudo,down=true,east=true,up=false] run say OK los tubos hacen curvas
execute unless block 200 -56 230 voltaje:tubo_viaje[forma=nudo,down=true,east=true,up=false] run say FALLO los tubos hacen curvas
execute if block 200 -60 230 voltaje:estacion_tubo[activa=true] run say OK la estación tiene energía
execute unless block 200 -60 230 voltaje:estacion_tubo[activa=true] run say FALLO la estación tiene energía
execute if entity @e[tag=viaja,x=218,y=-61,z=230,dx=5,dy=3,dz=5] run say OK el que viaja sale por la otra estación
execute unless entity @e[tag=viaja,x=218,y=-61,z=230,dx=5,dy=3,dz=5] run say FALLO el que viaja sale por la otra estación
execute unless entity @e[tag=viaja,x=218,y=-61,z=230,dx=5,dy=3,dz=5] run data get entity @e[tag=viaja,limit=1] Pos
execute unless entity @e[type=voltaje:viajero] run say OK no queda ningún viajero suelto
execute if entity @e[type=voltaje:viajero] run say FALLO no queda ningún viajero suelto
setblock 202 -60 209 air
