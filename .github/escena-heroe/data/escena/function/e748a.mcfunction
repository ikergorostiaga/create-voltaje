say ESCENA 748
voltaje_heroe emergencia 8 -60 -3 meteorito 54 -60 70
execute as @e[type=voltaje_heroe:meteorito] run data merge entity @s {Pos:[54d,2d,70d]}
schedule function escena:e749 40s
