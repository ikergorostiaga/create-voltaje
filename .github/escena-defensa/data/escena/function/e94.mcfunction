execute if block 0 -60 -170 voltaje_defensa:puerta_blindada[open=false] run say OK el botón cierra la puerta
execute unless block 0 -60 -170 voltaje_defensa:puerta_blindada[open=false] run say FALLO el botón cierra la puerta
item replace entity @a weapon.mainhand with voltaje_defensa:capsula_bunker
tp @a 50 -60 -122 180 10
kill @e[tag=orb]
summon voltaje_defensa:capsula_bunker 70.5 -58 -129.5
say ESCENA 94
schedule function escena:e95 18s
