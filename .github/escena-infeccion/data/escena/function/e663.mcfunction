ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
effect give @a saturation infinite 0 true
voltaje_infeccion contagiar @a 0
gamemode survival @a
give @a voltaje_infeccion:muestra_virus[voltaje_infeccion:cepa="infectado"] 2
give @a voltaje_infeccion:muestra_virus[voltaje_infeccion:cepa="bestia"] 2
give @a voltaje_infeccion:muestra_virus[voltaje_infeccion:cepa="trepador"] 2
give @a voltaje_infeccion:muestra_virus[voltaje_infeccion:cepa="hinchado"] 2
tp @a 40.5 220 2.4 180 32
schedule function escena:e663a 3s
