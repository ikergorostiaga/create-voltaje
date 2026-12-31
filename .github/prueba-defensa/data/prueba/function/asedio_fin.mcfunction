scoreboard players set rotos prueba 0
execute store result score rotos prueba run fill -3 -60 -3 3 -58 3 air replace voltaje_defensa:muro_blindado[grietas=0]
execute unless score rotos prueba matches 66.. run say OK el asedio daña los muros
execute if score rotos prueba matches 66.. run say FALLO el asedio daña los muros
execute if data block 0 -60 0 {Oleada:4,EnCurso:0b} run say OK el núcleo cae sin defensas (baja a la oleada 4)
execute unless data block 0 -60 0 {Oleada:4,EnCurso:0b} run say FALLO el núcleo cae sin defensas (baja a la oleada 4)
execute if block 0 -60 0 voltaje_defensa:nucleo_base run say OK el núcleo no se rompe
execute unless block 0 -60 0 voltaje_defensa:nucleo_base run say FALLO el núcleo no se rompe
# --- el taladrador contra los muros
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
setblock 0 -60 1 air
# tapa los cráteres que han dejado los zapadores
fill -12 -63 -12 12 -61 12 dirt replace air
fill -3 -60 -3 3 -58 -3 voltaje_defensa:muro_blindado
fill -3 -60 3 3 -58 3 voltaje_defensa:muro_blindado
fill -3 -60 -3 -3 -58 3 voltaje_defensa:muro_blindado
fill 3 -60 -3 3 -58 3 voltaje_defensa:muro_blindado
data merge block 0 -60 0 {Oleada:1,Vida:200,Energy:0}
schedule function prueba:taladro 2s
