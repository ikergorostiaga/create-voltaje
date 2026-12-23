summon husk 0 -60 -180 {NoAI:1b,Tags:["orb"],Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
tp @a 0 -60 -147 180 5
execute as @a run ride @s mount @e[tag=heli,limit=1]
say ESCENA 81
schedule function escena:e82 32s
