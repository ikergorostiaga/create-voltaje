setblock 234 -59 208 air destroy
execute if entity @e[type=item,x=233,y=-61,z=207,dx=3,dy=3,dz=3,nbt={Item:{id:"voltaje:maquina_recreativa",count:1}}] run say OK la recreativa se suelta una vez
execute unless entity @e[type=item,x=233,y=-61,z=207,dx=3,dy=3,dz=3,nbt={Item:{id:"voltaje:maquina_recreativa",count:1}}] run say FALLO la recreativa se suelta una vez
