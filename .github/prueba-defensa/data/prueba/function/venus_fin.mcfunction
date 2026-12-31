execute in voltaje_espacio:venus if entity @e[tag=cven,type=voltaje_espacio:cohete_marciano,x=-3000,y=234,z=-3000,dx=6000,dy=8,dz=6000,nbt={Estado:0}] run say OK el cohete se posa en la ciudad flotante
execute in voltaje_espacio:venus unless entity @e[tag=cven,type=voltaje_espacio:cohete_marciano,x=-3000,y=234,z=-3000,dx=6000,dy=8,dz=6000,nbt={Estado:0}] run say FALLO el cohete se posa en la ciudad flotante
execute in voltaje_espacio:venus run data get entity @e[tag=cven,type=voltaje_espacio:cohete_marciano,limit=1] Pos
execute in voltaje_espacio:venus run kill @e[tag=cven]
voltaje_espacio venus fin
say OK (dato) lo de Venus está visto
