voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
voltaje_cromo poner @a[limit=1] columna_bateria legendario
voltaje_cromo poner @a[limit=1] acelerador legendario
voltaje_cromo poner @a[limit=1] cuchillas_mantis legendario
tp @a 0.5 -60 -12.5 0 0
say ESCENA 436
schedule function escena:e437 20s
