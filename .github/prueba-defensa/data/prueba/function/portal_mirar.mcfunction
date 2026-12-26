execute as @e[tag=pviaja] run data get entity @s Pos
execute in voltaje_espacio:luna if entity @e[tag=pviaja,x=-42,y=249,z=-43,dx=6,dy=6,dz=6] run say OK lo que cruza el portal sale en la Luna
execute in voltaje_espacio:luna unless entity @e[tag=pviaja,x=-42,y=249,z=-43,dx=6,dy=6,dz=6] run say FALLO lo que cruza el portal sale en la Luna
execute in voltaje_espacio:luna if entity @e[tag=pcarro,x=-42,y=249,z=-43,dx=6,dy=6,dz=6] as @e[tag=ppasa] on vehicle run say OK y un vehículo pasa con quien lleva dentro
execute in voltaje_espacio:luna unless entity @e[tag=pcarro,x=-42,y=249,z=-43,dx=6,dy=6,dz=6] run say FALLO y un vehículo pasa con quien lleva dentro
execute unless entity @e[tag=ppasa] run say FALLO y un vehículo pasa con quien lleva dentro
execute in voltaje_espacio:luna run setblock -40 256 -40 air
schedule function prueba:portal_fin 3s
