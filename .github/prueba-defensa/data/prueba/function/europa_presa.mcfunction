execute in voltaje_espacio:europa at @e[type=voltaje_espacio:leviatan,limit=1] run summon iron_golem ~8 ~ ~ {NoAI:1b,NoGravity:1b,Tags:["luna","epresa"]}
execute if entity @e[type=voltaje_espacio:leviatan] run say OK y el leviatán contesta
execute unless entity @e[type=voltaje_espacio:leviatan] run say FALLO y el leviatán contesta
damage @e[type=voltaje_espacio:leviatan,limit=1] 2 minecraft:mob_attack by @e[tag=epresa,limit=1]
