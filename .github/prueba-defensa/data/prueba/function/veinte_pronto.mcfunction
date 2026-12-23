# a medio camino, dentro del tubo
execute if entity @e[tag=viaja,x=199,y=-61,z=229,dx=22,dy=7,dz=2] run say OK el tubo se lleva al que viaja
execute unless entity @e[tag=viaja,x=199,y=-61,z=229,dx=22,dy=7,dz=2] run say FALLO el tubo se lleva al que viaja
setblock 206 -59 202 air destroy
