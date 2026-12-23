kill @e[tag=orb]
setblock -15 -55 -146 barrier
tp @a -8 -56 -147 150 22
summon husk -15 -59 -162 {Tags:["orb"],attributes:[{id:"minecraft:generic.movement_speed",base:0}]}
schedule function escena:e92b 4s
say ESCENA 92
schedule function escena:e93 12s
