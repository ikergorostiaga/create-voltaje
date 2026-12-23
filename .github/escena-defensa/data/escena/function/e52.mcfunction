execute if entity @e[tag=mecha,nbt={Balas:200}] run say FALLO el mecha dispara
execute unless entity @e[tag=mecha,nbt={Balas:200}] run say OK el mecha dispara
execute as @a run ride @s dismount
kill @e[tag=tanque]
kill @e[tag=orb]
summon husk 54 -60 -110 {NoAI:1b,Tags:["orb"],Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
summon voltaje_defensa:tanque 54 -60 -80 {Energia:600000,Vida:400,Balas:200,Pesada:16,Rotation:[180f,0f],Tags:["tanque"]}
tp @a 54 -60 -76 180 5
execute as @a run ride @s mount @e[tag=tanque,limit=1]
say ESCENA 52
schedule function escena:e53 20s
