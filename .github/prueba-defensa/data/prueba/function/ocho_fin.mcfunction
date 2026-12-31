execute if data block 0 -60 0 {Fase:3} run say OK al caer el otro núcleo ganas la guerra
execute unless data block 0 -60 0 {Fase:3} run say FALLO al caer el otro núcleo ganas la guerra
execute if block 60 -60 0 voltaje_defensa:nucleo_guerra run say OK el núcleo vencido sigue en su sitio
execute unless block 60 -60 0 voltaje_defensa:nucleo_guerra run say FALLO el núcleo vencido sigue en su sitio
setblock 0 -60 0 air
setblock 60 -60 0 air
fill 54 -63 -6 66 -62 6 dirt
fill 54 -61 -6 66 -61 6 grass_block
fill 54 -60 -6 66 -58 6 air
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
schedule function prueba:cromo 2s
