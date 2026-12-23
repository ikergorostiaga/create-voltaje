summon husk 6 -60 72 {NoAI:1b,Tags:["orb"]}
summon husk 13 -60 74 {NoAI:1b,Tags:["orb"]}
tp @a 9.5 -60 62 0 5
summon voltaje_defensa:asiento_torreta 9.5 -59.5 60.5
ride @a[limit=1] mount @e[type=voltaje_defensa:asiento_torreta,limit=1]
say ESCENA 31
schedule function escena:e32 12s
