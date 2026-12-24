execute if entity @e[tag=seis_cae,x=80,y=-58,z=85,dx=20,dy=12,dz=20] run say OK el platillo sin piloto baja despacio
execute unless entity @e[tag=seis_cae,x=80,y=-58,z=85,dx=20,dy=12,dz=20] run say FALLO el platillo sin piloto baja despacio
data get entity @e[tag=seis_cae,limit=1] Pos
