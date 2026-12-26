ride @p dismount
kill @e[tag=nave]
gamemode spectator @a
data merge entity @e[tag=dron,limit=1] {NoAI:1b}
execute at @e[tag=dron,limit=1] run tp @a ^1.6 ^0.8 ^3.4 facing entity @e[tag=dron,limit=1]
say ESCENA 332
schedule function escena:e333 10s
