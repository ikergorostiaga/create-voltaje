item replace entity @a weapon.mainhand with voltaje_defensa:misil_nuclear
time set 18000
data merge block -10 -60 -80 {EnCurso:1b,Vida:200,Noche:1,PorSalir:40,Quedan:40,Total:40,Oleada:9}
tp @a -10 -60 -66 180 0
say ESCENA 59
schedule function escena:e60 10s
