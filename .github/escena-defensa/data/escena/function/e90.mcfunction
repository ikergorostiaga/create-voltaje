clear @a
kill @e[type=item]
gamemode creative @a
data merge block -38 -60 -158 {Energy:20000}
fill -37 -53 -147 -35 -53 -147 barrier
tp @a -36 -52 -147 180 35
summon husk -36 -57 -156 {Tags:["orb"],attributes:[{id:"minecraft:generic.movement_speed",base:0}]}
say ESCENA 90
schedule function escena:e91 10s
