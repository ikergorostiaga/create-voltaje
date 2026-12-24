execute in voltaje_espacio:luna as @e[tag=cohete,x=0] run data get entity @s Pos
execute in voltaje_espacio:luna if entity @e[tag=cohete,x=240,y=0,z=240,dx=31,dy=250,dz=31,nbt={Estado:0}] run say OK el cohete se posa en la Luna
execute in voltaje_espacio:luna unless entity @e[tag=cohete,x=240,y=0,z=240,dx=31,dy=250,dz=31,nbt={Estado:0}] run say FALLO el cohete se posa en la Luna
execute in voltaje_espacio:luna if entity @e[tag=piloto,x=240,y=0,z=240,dx=31,dy=250,dz=31] run say OK con su piloto
execute in voltaje_espacio:luna unless entity @e[tag=piloto,x=240,y=0,z=240,dx=31,dy=250,dz=31] run say FALLO con su piloto
execute if entity @e[tag=cohete,nbt={Gasolina:7000}] run say OK y ha gastado la gasolina del viaje
execute unless entity @e[tag=cohete,nbt={Gasolina:7000}] run say FALLO y ha gastado la gasolina del viaje
data merge entity @e[tag=cohete,limit=1] {Estado:1,Ticks:0}
schedule function prueba:luna_vuelta 42s
