voltaje_cromo ritmo 20
gamemode creative @a
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
voltaje_cromo poner @a[limit=1] columna_bateria legendario
voltaje_cromo poner @a[limit=1] cuchillas_mantis legendario
voltaje_cromo poner @a[limit=1] lanzamisiles legendario
voltaje_cromo poner @a[limit=1] acelerador legendario
voltaje_cromo poner @a[limit=1] berserker legendario
voltaje_cromo poner @a[limit=1] piel_blindada legendario
voltaje_cromo poner @a[limit=1] segundo_corazon legendario
voltaje_cromo poner @a[limit=1] piernas_titanio legendario
voltaje_cromo poner @a[limit=1] ojo_tactico legendario
voltaje_cromo poner @a[limit=1] digestor legendario
voltaje_cromo poner @a[limit=1] nanobots legendario
voltaje_cromo poner @a[limit=1] branquias legendario
voltaje_cromo poner @a[limit=1] camuflaje legendario
voltaje_cromo poner @a[limit=1] ojo_nocturno legendario
tp @a 0.5 -60 4.5 180 5
say ESCENA 440
schedule function escena:e441 22s
