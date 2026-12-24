execute if block 230 -60 202 voltaje:maquina_recreativa[activa=true] run say OK la recreativa se enciende con la energía que le entra por arriba
execute unless block 230 -60 202 voltaje:maquina_recreativa[activa=true] run say FALLO la recreativa se enciende con la energía que le entra por arriba
execute if block 230 -59 202 voltaje:maquina_recreativa[activa=true,half=upper] run say OK y se enciende entera
execute unless block 230 -59 202 voltaje:maquina_recreativa[activa=true,half=upper] run say FALLO y se enciende entera
execute if block 234 -60 202 voltaje:maquina_recreativa[activa=false] run say OK sin energía sigue apagada
execute unless block 234 -60 202 voltaje:maquina_recreativa[activa=false] run say FALLO sin energía sigue apagada
execute if data block 230 -60 202 Records[0][{Nombre:"iker",Puntos:500}] run say OK la recreativa guarda los récords
execute unless data block 230 -60 202 Records[0][{Nombre:"iker",Puntos:500}] run say FALLO la recreativa guarda los récords
execute if entity @e[type=item,x=233,y=-61,z=207,dx=3,dy=3,dz=3,nbt={Item:{id:"voltaje:maquina_recreativa",count:1}}] run say OK la recreativa se suelta una vez
execute unless entity @e[type=item,x=233,y=-61,z=207,dx=3,dy=3,dz=3,nbt={Item:{id:"voltaje:maquina_recreativa",count:1}}] run say FALLO la recreativa se suelta una vez
execute if block 234 -60 208 air run say OK y no queda media
execute unless block 234 -60 208 air run say FALLO y no queda media
execute if entity @e[tag=avi,x=400,y=-50,z=430,dx=31,dy=300,dz=200] run say OK la avioneta corre, despega y sube
execute unless entity @e[tag=avi,x=400,y=-50,z=430,dx=31,dy=300,dz=200] run say FALLO la avioneta corre, despega y sube
execute if entity @e[tag=piloto_avi,x=400,y=-50,z=430,dx=31,dy=300,dz=200] run say OK y el piloto va dentro
execute unless entity @e[tag=piloto_avi,x=400,y=-50,z=430,dx=31,dy=300,dz=200] run say FALLO y el piloto va dentro
execute as @e[tag=avi] run data get entity @s Pos
execute as @e[tag=avi] run data get entity @s Rotation
execute as @e[tag=avi] store result score avi prueba run data get entity @s Energia
execute if score avi prueba matches 990000..999000 run say OK el motor de la avioneta gasta batería
execute unless score avi prueba matches 990000..999000 run say FALLO el motor de la avioneta gasta batería
scoreboard players get avi prueba
execute if entity @e[tag=avi_vacia,x=418,y=-61,z=402,dx=5,dy=3,dz=5] run say OK sin batería no se mueve
execute unless entity @e[tag=avi_vacia,x=418,y=-61,z=402,dx=5,dy=3,dz=5] run say FALLO sin batería no se mueve
execute as @e[tag=avi_planea] run data get entity @s Pos
execute if entity @e[tag=avi_planea,x=425,y=0,z=440,dx=14,dy=45,dz=200] run say OK sin motor planea en vez de caer a plomo
execute unless entity @e[tag=avi_planea,x=425,y=0,z=440,dx=14,dy=45,dz=200] run say FALLO sin motor planea en vez de caer a plomo
execute as @e[tag=avi_carga] store result score carga prueba run data get entity @s Energia
execute if score carga prueba matches 1000.. run say OK el poste de carga carga la avioneta
execute unless score carga prueba matches 1000.. run say FALLO el poste de carga carga la avioneta
kill @e[tag=avi]
kill @e[tag=avi_vacia]
kill @e[tag=avi_planea]
kill @e[tag=avi_carga]
kill @e[tag=piloto_avi]
