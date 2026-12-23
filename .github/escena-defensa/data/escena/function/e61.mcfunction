item replace entity @a weapon.mainhand with air
data merge block -10 -60 -80 {EnCurso:1b,Vida:200,Noche:2,PorSalir:40,Quedan:40,Total:40,Oleada:9}
summon voltaje_defensa:meteorito -4 -20 -96 {Motion:[-0.2,-0.8,0.1]}
tp @a -10 -60 -60 180 -12
say ESCENA 61
schedule function escena:e62 14s
