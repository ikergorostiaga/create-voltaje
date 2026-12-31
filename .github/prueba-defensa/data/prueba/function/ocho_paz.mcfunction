execute if data block 0 -60 0 {Fase:0} run say OK vuelve la paz
execute unless data block 0 -60 0 {Fase:0} run say FALLO vuelve la paz
function prueba:ocho_terreno with storage prueba:guerra
# y ahora, dos núcleos entre ellos
setblock 1 -60 0 air
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
setblock 60 -60 0 voltaje_defensa:nucleo_guerra
data merge block 60 -60 0 {Prisa:1b}
schedule function prueba:ocho_reta 3s
