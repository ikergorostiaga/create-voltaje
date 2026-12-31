execute if block 2000 -60 2000 voltaje_cromo:sillon_inmersion[parte=pies] if block 2000 -60 1999 voltaje_cromo:sillon_inmersion[parte=cabecera] run say OK el sillón de inmersión ocupa dos bloques
execute unless block 2000 -60 2000 voltaje_cromo:sillon_inmersion[parte=pies] run say FALLO el sillón de inmersión ocupa dos bloques
execute if block 2001 -60 1999 voltaje:cable[west=true] run say OK el cable se engancha a la cabecera
execute unless block 2001 -60 1999 voltaje:cable[west=true] run say FALLO el cable se engancha a la cabecera
execute store result score cr prueba run execute positioned 2008 -58 2004 if entity @e[tag=cib,distance=..30]
execute if score cr prueba matches 5 run say OK los programas malos aparecen y siguen ahí
execute unless score cr prueba matches 5 run say FALLO los programas malos aparecen y siguen ahí
setblock 2000 -60 2000 air destroy
execute if block 2000 -60 1999 air run say OK al romper el sillón se van los dos trozos
execute unless block 2000 -60 1999 air run say FALLO al romper el sillón se van los dos trozos
execute store result score cr prueba run execute positioned 2000 -60 2000 if entity @e[type=item,distance=..5]
execute if score cr prueba matches 1 run say OK y suelta un solo sillón
execute unless score cr prueba matches 1 run say FALLO y suelta un solo sillón
execute positioned 2000 -60 2000 run kill @e[type=item,distance=..5]
execute positioned 2008 -58 2004 run tp @e[tag=cib,distance=..40] 2008 -400 2004
setblock 2004 -60 2000 air
setblock 2001 -60 1999 air
forceload remove 2000 2000
schedule function prueba:jurasico 2s
