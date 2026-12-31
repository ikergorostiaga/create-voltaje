ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
kill @e[type=voltaje_cromo:aerocoche,tag=mio]
voltaje_cromo ciudad ir @a[limit=1] PARADA -34.5 0.2 -12 0 -8
schedule function escena:e539p 6s
