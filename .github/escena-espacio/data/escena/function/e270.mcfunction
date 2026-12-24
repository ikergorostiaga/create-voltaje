kill @e[tag=mala]
effect clear @a
clear @a
gamemode survival @a
item replace entity @a hotbar.0 with voltaje_espacio:pistola_gravedad[voltaje:energia=100000]
kill @e[tag=vaca]
summon cow 34 -60 24 {Tags:["vaca"],NoAI:0b}
tp @a 34 -60 18.5 0 12
say ESCENA 270
schedule function escena:e271 18s
