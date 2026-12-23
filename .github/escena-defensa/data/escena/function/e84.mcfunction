execute if entity @e[tag=sub,nbt={Pesada:8}] run say FALLO el submarino lanza torpedos
execute unless entity @e[tag=sub,nbt={Pesada:8}] run say OK el submarino lanza torpedos
execute as @a run ride @s dismount
kill @e[tag=sub]
kill @e[tag=orb]
tp @a 50 -60 -140 180 3
summon husk 50 -60 -152 {NoAI:1b,Tags:["orb"],Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
summon husk 53 -60 -156 {NoAI:1b,Tags:["orb"],Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
item replace entity @a hotbar.1 with voltaje_defensa:balas 64
item replace entity @a hotbar.2 with voltaje_defensa:misil 16
item replace entity @a weapon.mainhand with voltaje_defensa:pistola
say ESCENA 84
schedule function escena:e85 13s
