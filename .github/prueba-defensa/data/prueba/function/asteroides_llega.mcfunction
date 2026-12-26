execute in voltaje_espacio:asteroides run data get entity @e[tag=cast,type=voltaje_espacio:cohete_marciano,limit=1] Pos
execute in voltaje_espacio:asteroides if entity @e[tag=cast,type=voltaje_espacio:cohete_marciano,x=-3,y=126,z=-3,dx=6,dy=6,dz=6,nbt={Estado:0}] run say OK el cohete se posa en el puesto minero
execute in voltaje_espacio:asteroides unless entity @e[tag=cast,type=voltaje_espacio:cohete_marciano,x=-3,y=126,z=-3,dx=6,dy=6,dz=6,nbt={Estado:0}] run say FALLO el cohete se posa en el puesto minero
execute in voltaje_espacio:asteroides if block 0 128 0 voltaje:plataforma_lanzamiento[formado=true] run say OK el puesto minero tiene su plataforma
execute in voltaje_espacio:asteroides unless block 0 128 0 voltaje:plataforma_lanzamiento[formado=true] run say FALLO el puesto minero tiene su plataforma
execute in voltaje_espacio:asteroides if data block -5 129 14 {Cerrada:1b} run say OK el taller del puesto minero se puede cerrar
execute in voltaje_espacio:asteroides unless data block -5 129 14 {Cerrada:1b} run say FALLO el taller del puesto minero se puede cerrar
