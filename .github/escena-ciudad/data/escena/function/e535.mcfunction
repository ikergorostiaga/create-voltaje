ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
voltaje_cromo ciudad ir @a[limit=1] PARADA 0 0 0 42 0
item replace entity @a hotbar.0 with voltaje_cromo:telefono
give @a voltaje_cromo:credito 60
voltaje_cromo ciudad fama @a[limit=1] 0 30
schedule function escena:e535p 9s
