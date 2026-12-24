execute if entity @e[tag=plati,nbt={Energia:900000}] run say FALLO el platillo gasta
execute unless entity @e[tag=plati,nbt={Energia:900000}] run say OK el platillo gasta
data get entity @e[tag=plati,limit=1] Pos
execute as @a run ride @s dismount
kill @e[tag=plati]
kill @e[tag=orb6]
kill @e[type=pig]
time set 13800
summon husk 140 -60 -281 {NoAI:1b,Tags:["orb6"],Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
summon husk 143 -60 -285 {NoAI:1b,Tags:["orb6"],Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
tp @a 140 -60 -270 180 3
item replace entity @a weapon.mainhand with voltaje_defensa:fusil_plasma[voltaje:energia=40000]
say ESCENA 293
schedule function escena:e294 15s
