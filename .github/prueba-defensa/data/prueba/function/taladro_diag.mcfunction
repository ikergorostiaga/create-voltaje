execute if data block 0 -60 0 {EnCurso:1b} run say sigue aquí (en curso)
execute if entity @e[tag=taladro,nbt={NeoForgeData:{NucleoDefensa:4036L}}] run say sigue aquí (tiene núcleo)
execute positioned 9.5 -60 0.5 if entity @e[tag=taladro,distance=..1] run say sigue aquí (no se ha movido)
execute positioned 4.5 -60 0.5 if entity @e[tag=taladro,distance=..0.8] run say sigue aquí (junto al muro)
execute positioned 0.5 -60 0.5 if entity @e[tag=taladro,distance=..3] run say sigue aquí (dentro)
execute unless entity @e[tag=taladro,x=-20,y=-64,z=-20,dx=40,dy=20,dz=40] run say sigue aquí (lejos)
execute if block 3 -59 0 voltaje_defensa:muro_blindado[grietas=0] run say sigue aquí (muro entero)
execute if entity @e[tag=taladro,nbt={OnGround:1b}] run say sigue aquí (en el suelo)
schedule function prueba:taladro_diag 60t
