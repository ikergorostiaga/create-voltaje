# --- la guerra de bases (0.6.0). Primero, contra la Máquina
time set noon
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
setblock 0 -60 0 voltaje_defensa:nucleo_guerra
data merge block 0 -60 0 {Energy:100000,Dificultad:2,Prisa:1b}
schedule function prueba:ocho_empieza 4s
