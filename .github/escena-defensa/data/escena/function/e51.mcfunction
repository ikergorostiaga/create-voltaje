summon husk 48 -60 -100 {NoAI:1b,Tags:["orb"],Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
kill @e[tag=mecha]
summon voltaje_defensa:mecha 48 -60 -80 {Energia:400000,Vida:250,Balas:200,Pesada:16,Rotation:[180f,0f],Tags:["mecha"]}
tp @a 48 -60 -78 180 5
execute as @a run ride @s mount @e[tag=mecha,limit=1]
say ESCENA 51
schedule function escena:e52 20s
