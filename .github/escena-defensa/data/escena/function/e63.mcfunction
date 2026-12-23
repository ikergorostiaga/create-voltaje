# el tanque de cerca: uno solo, mirando hacia abajo (desde atrás), hacia arriba (desde delante) y disparando; y dos dentro
execute as @a run ride @s dismount
kill @e[tag=tanque]
kill @e[tag=orb]
kill @e[type=item]
clear @a
summon husk 54 -60 -110 {NoAI:1b,Tags:["orb"],Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
summon voltaje_defensa:tanque 54 -60 -80 {Energia:600000,Vida:400,Balas:200,Pesada:16,Rotation:[180f,0f],Tags:["tanque"]}
tp @a 54 -60 -76 180 40
execute as @a run ride @s mount @e[tag=tanque,limit=1]
say ESCENA 63
schedule function escena:e64 11s
