# (a una piscina en medio de lo que está cargado, para que no se salga y se quede parado)
execute in voltaje_espacio:europa run fill -14 62 -14 14 90 14 water
execute as @e[type=voltaje_espacio:leviatan] in voltaje_espacio:europa run tp @s 0 74 0
execute in voltaje_espacio:europa positioned 9 74 0 run summon iron_golem ~ ~ ~ {NoAI:1b,NoGravity:1b,Tags:["luna","epresa"]}
execute if entity @e[type=voltaje_espacio:leviatan] run say OK y el leviatán contesta
execute unless entity @e[type=voltaje_espacio:leviatan] run say FALLO y el leviatán contesta
damage @e[type=voltaje_espacio:leviatan,limit=1] 2 minecraft:mob_attack by @e[tag=epresa,limit=1]
