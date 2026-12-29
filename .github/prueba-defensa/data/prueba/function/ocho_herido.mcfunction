execute if data block 0 -60 0 {Fase:3} run say OK tirar el núcleo de la Máquina acaba la guerra
execute unless data block 0 -60 0 {Fase:3} run say FALLO tirar el núcleo de la Máquina acaba la guerra
execute if entity @e[type=item,x=0,y=-60,z=0,distance=..6,nbt={Item:{id:"voltaje_defensa:chatarra_asedio"}}] run say OK la victoria da su botín
execute unless entity @e[type=item,x=0,y=-60,z=0,distance=..6,nbt={Item:{id:"voltaje_defensa:chatarra_asedio"}}] run say FALLO la victoria da su botín
execute unless entity @e[type=!player,nbt={NeoForgeData:{NucleoDefensa:4036L}}] run say OK los enemigos se van al acabar la guerra
execute if entity @e[type=!player,nbt={NeoForgeData:{NucleoDefensa:4036L}}] run say FALLO los enemigos se van al acabar la guerra
schedule function prueba:ocho_paz 13s
