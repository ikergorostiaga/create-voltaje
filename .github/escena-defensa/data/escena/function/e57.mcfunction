effect clear @a
tp @a 24 -60 -60 0 6
summon husk 18 -60 -48 {NoAI:1b,Tags:["orb"],Rotation:[180f,0f]}
summon husk 22 -60 -48 {NoAI:1b,Tags:["orb"],Rotation:[180f,0f]}
summon husk 26 -60 -48 {NoAI:1b,Tags:["orb"],Rotation:[180f,0f]}
summon husk 29 -60 -47 {Tags:["orb"],Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0}]}
summon husk 33 -60 -48 {Tags:["orb"],Rotation:[180f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0}]}
summon voltaje_defensa:granada 18 -58 -50 {Tipo:0}
summon voltaje_defensa:granada 22 -58 -50 {Tipo:1}
summon voltaje_defensa:granada 26 -58 -50 {Tipo:2}
summon voltaje_defensa:granada 31 -59 -49 {Tipo:3}
say ESCENA 57
schedule function escena:e58 12s
