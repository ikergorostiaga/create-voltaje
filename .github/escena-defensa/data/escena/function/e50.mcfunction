kill @e[tag=orb]
item replace entity @a hotbar.4 with voltaje_defensa:chatarra_asedio 40
setblock -10 -60 -80 voltaje_defensa:nucleo_base
data merge block -10 -60 -80 {Energy:60000,Vida:120,Oleada:9,Noche:3,Dificultad:2}
tp @a -9.5 -60 -77.4 180 32
say ESCENA 50
schedule function escena:e51 14s
