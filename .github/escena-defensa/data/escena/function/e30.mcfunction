setblock 6 -59 90 barrier
tp @a 6 -58 90 180 2
kill @e[tag=orb]
summon husk 4 -60 76 {NoAI:1b,Tags:["orb"],Health:20f}
summon husk 8 -60 74 {NoAI:1b,Tags:["orb"],Health:20f}
summon voltaje_defensa:rayo_orbital 6 -60 76
say ESCENA 30
schedule function escena:e31 9s
