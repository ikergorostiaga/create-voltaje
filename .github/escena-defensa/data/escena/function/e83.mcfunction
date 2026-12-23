gamemode creative @a
summon drowned 22 -58 -169 {NoAI:1b,Tags:["orb"],Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
tp @a 22 -56 -153 180 0
execute as @a run ride @s mount @e[tag=sub,limit=1]
say ESCENA 83
schedule function escena:e84 24s
