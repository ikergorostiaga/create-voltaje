execute if block 706 -60 706 air run say OK al romper un trozo cae el laboratorio entero
execute unless block 706 -60 706 air run say FALLO al romper un trozo cae el laboratorio entero
execute if entity @e[type=item,nbt={Item:{id:"voltaje:muestra_adn"}}] run say OK una quimera deja sus muestras
execute unless entity @e[type=item,nbt={Item:{id:"voltaje:muestra_adn"}}] run say FALLO una quimera deja sus muestras
kill @e[tag=gmalo]
kill @e[type=item,x=700,y=-61,z=700,dx=36,dy=12,dz=36]
forceload remove 700 700 735 735
