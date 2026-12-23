# el patinete: se pone y se monta con clic derecho de verdad
fill -20 220 -20 20 220 20 smooth_stone
tp @a 0.5 221 -10.5 0 35
item replace entity @a weapon.mainhand with voltaje:patinete_electrico
kill @e[type=voltaje:patinete]
say ESCENA 9
schedule function escena:e10 20s
