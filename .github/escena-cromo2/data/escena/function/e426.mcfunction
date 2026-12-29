voltaje_cromo ritmo 20
time set 13400
clear @a
kill @e[type=!player]
summon voltaje_cromo:voluntario -2.6 -60 6.5 {Tags:["a1"],PersistenceRequired:1b,NoAI:1b,Rotation:[165f,0f]}
voltaje_cromo poner @e[tag=a1,limit=1] cuchillas_mantis legendario
summon voltaje_cromo:voluntario 0.5 -60 6.5 {Tags:["a2"],PersistenceRequired:1b,NoAI:1b,Rotation:[180f,0f]}
voltaje_cromo poner @e[tag=a2,limit=1] brazos_gorila raro
voltaje_cromo poner @e[tag=a2,limit=1] lanzamisiles raro
summon voltaje_cromo:voluntario 3.6 -60 6.5 {Tags:["a3"],PersistenceRequired:1b,NoAI:1b,Rotation:[195f,0f]}
voltaje_cromo poner @e[tag=a3,limit=1] latigo_energia legendario
voltaje_cromo poner @e[tag=a3,limit=1] cubierta_hackeo legendario
voltaje_cromo poner @e[tag=a1,limit=1] acelerador raro
tp @a 0.5 -60 2.6 facing 0.5 -60.52 6.5
schedule function escena:e426r 2s
say ESCENA 426
schedule function escena:e427 14s
