# el jugador se sienta de verdad en la tripulada, con clic derecho, y dispara al que tiene delante
data merge block 9 -60 60 {Energy:60000,Cargador:0,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:64}]}}
setblock 12 -60 60 air
kill @e[type=voltaje_defensa:dron_centinela]
summon husk 9.5 -60 64.6 {NoAI:1b,Tags:["orb"],Rotation:[180f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
summon husk 5 -60 70 {NoAI:1b,Tags:["orb"],Rotation:[180f,0f]}
summon husk 14 -60 72 {NoAI:1b,Tags:["orb"],Rotation:[180f,0f]}
tp @a 9.5 -60 57.4 0 18
say ESCENA 31
schedule function escena:e32 16s
