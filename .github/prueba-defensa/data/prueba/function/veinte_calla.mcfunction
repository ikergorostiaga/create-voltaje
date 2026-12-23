execute if block 202 -60 210 voltaje:equipo_sonido[activa=false] run say OK sin señal la música se para
execute unless block 202 -60 210 voltaje:equipo_sonido[activa=false] run say FALLO sin señal la música se para
execute if block 222 -60 210 voltaje:altavoz[activa=false] run say OK y el altavoz se calla
execute unless block 222 -60 210 voltaje:altavoz[activa=false] run say FALLO y el altavoz se calla
kill @e[tag=viaja]
kill @e[type=item,x=199,y=-61,z=199,dx=30,dy=6,dz=30]
fill 199 -60 199 224 -54 232 air
forceload remove 200 200 239 239
