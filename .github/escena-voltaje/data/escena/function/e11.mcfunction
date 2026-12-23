# la pista de aceleración: un jugador de verdad pasa por encima y tiene que gastar energía
ride @p dismount
item replace entity @a weapon.mainhand with air
fill -10 221 -14 -10 221 14 voltaje:pista_aceleracion[facing=north]
tp @a -5.5 222.5 0.5 100 35
say ESCENA 11
schedule function escena:e11b 3s
