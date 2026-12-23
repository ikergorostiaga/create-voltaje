kill @e[tag=orb]
item replace entity @a weapon.mainhand with voltaje_defensa:escudo_electrico[voltaje:energia=200000]
tp @a 24 -60 -60 0 0
say ESCENA 58
schedule function escena:e59 16s
