voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
voltaje_cromo poner @a[limit=1] columna_bateria legendario
voltaje_cromo poner @a[limit=1] cuchillas_mantis comun
voltaje_cromo poner @a[limit=1] lanzamisiles comun
voltaje_cromo poner @a[limit=1] acelerador comun
voltaje_cromo poner @a[limit=1] berserker comun
voltaje_cromo poner @a[limit=1] piel_blindada comun
voltaje_cromo poner @a[limit=1] segundo_corazon comun
voltaje_cromo poner @a[limit=1] piernas_titanio comun
voltaje_cromo poner @a[limit=1] ojo_tactico comun
voltaje_cromo poner @a[limit=1] digestor comun
summon pig 3.5 -60 7.5 {PersistenceRequired:1b}
summon villager -3.5 -60 8.5 {PersistenceRequired:1b,NoAI:1b,Rotation:[180f,0f]}
tp @a 0.5 -60 1.5 0 0
schedule function escena:e439b 5s
say ESCENA 439
schedule function escena:e440 24s
