summon voltaje_cromo:voluntario 0.5 -60 3.5 {Tags:["p"],PersistenceRequired:1b,NoAI:1b,Rotation:[180f,0f]}
voltaje_cromo poner @e[tag=p,limit=1] piernas_resorte comun
voltaje_cromo tumbar 0 -60 0 @e[tag=p,limit=1]
tp @a 2.9 -59.4 1.6 facing 0.4 -60.72 -0.3
schedule function escena:e413b 2s
say ESCENA 413
schedule function escena:e414 16s
