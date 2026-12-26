execute if entity @e[type=voltaje:dron_constructor,x=490,y=-62,z=478,dx=20,dy=20,dz=18] run say OK salen los drones constructores
execute unless entity @e[type=voltaje:dron_constructor,x=490,y=-62,z=478,dx=20,dy=20,dz=18] run say FALLO salen los drones constructores
execute if block 500 -60 490 voltaje:base_constructora[activa=true] run say OK la base constructora se enciende
execute unless block 500 -60 490 voltaje:base_constructora[activa=true] run say FALLO la base constructora se enciende
