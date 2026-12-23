item replace entity @a weapon.mainhand with voltaje_defensa:granada_explosiva
data merge block -10 -60 -80 {EnCurso:1b,Vida:200,Noche:3,PorSalir:40,Quedan:40,Total:40,Oleada:9}
tp @a -10 -60 -66 180 -12
say ESCENA 60
schedule function escena:e61 10s
