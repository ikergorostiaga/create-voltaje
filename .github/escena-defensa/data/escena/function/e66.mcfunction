execute if entity @e[tag=orb,nbt={Health:1000f}] run say FALLO el obus da en la mira
execute unless entity @e[tag=orb,nbt={Health:1000f}] run say OK el obus da en la mira
kill @e[tag=orb]
summon husk 54 -60 -110 {NoAI:1b,Tags:["orb"],Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
# de artillero, con otro delante
execute as @a run ride @s dismount
summon villager 54 -60 -76 {NoAI:1b,Tags:["conductor"],Rotation:[180f,0f]}
ride @e[tag=conductor,limit=1] mount @e[tag=tanque,limit=1]
tp @a 54 -60 -76 180 1.5
execute as @a run ride @s mount @e[tag=tanque,limit=1]
say ESCENA 66
schedule function escena:e67 12s
