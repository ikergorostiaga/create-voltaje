execute if block -79 -59 60 voltaje_defensa:silo_misiles[formado=false] if block -80 -60 60 voltaje_defensa:carcasa_silo[parte=64] run say OK el silo roto se suelta
execute unless block -80 -60 60 voltaje_defensa:carcasa_silo[parte=64] run say FALLO el silo roto se suelta
fill -80 -60 59 -78 -57 62 air
fill 80 -60 36 83 -57 70 air
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
# oleada 15: el jefe es el Gusano. En Pesadilla, para que venga de todo
setblock -40 -60 0 voltaje_defensa:nucleo_base
data merge block -40 -60 0 {Oleada:15,Vida:200,Energy:0,Dificultad:3}
setblock -40 -60 1 redstone_block
schedule function prueba:gusano_mirar 6s
schedule function prueba:gusano_fin 32s
