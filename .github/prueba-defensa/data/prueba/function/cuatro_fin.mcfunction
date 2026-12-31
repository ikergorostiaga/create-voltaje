execute if block -29 -58 95 air if block -29 -60 98 voltaje_defensa:puente_levadizo[alzado=false] run say OK el puente vuelve a bajar
execute unless block -29 -58 95 air run say FALLO el puente quita la hoja al bajar
execute unless block -29 -60 98 voltaje_defensa:puente_levadizo[alzado=false] run say FALLO el puente vuelve a bajar
execute if block 30 -61 95 grass_block if block 27 -58 92 air if block 30 -60 97 air run say OK el búnker se pliega y deja la hierba como estaba
execute unless block 30 -61 95 grass_block run say FALLO el búnker deja la hierba como estaba
execute unless block 27 -58 92 air run say FALLO el búnker quita las paredes
execute unless block 30 -60 97 air run say FALLO el búnker quita la consola
execute if block 28 -59 94 stone run say OK al plegarse no toca lo que has puesto dentro
execute unless block 28 -59 94 stone run say FALLO al plegarse no toca lo que has puesto dentro
execute if entity @e[type=item,nbt={Item:{id:"voltaje_defensa:capsula_bunker"}}] run say OK el búnker devuelve la cápsula
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_defensa:capsula_bunker"}}] run say FALLO el búnker devuelve la cápsula
fill -60 -60 88 70 -52 108 air
fill -52 -63 92 -48 -62 104 dirt
fill -52 -61 92 -48 -61 104 grass_block
fill 58 -62 100 68 -61 106 dirt
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
schedule function prueba:cinco 3s
