# solo, a 30 bloques: el obús tiene que dar en lo que hay en la mira
execute as @a run ride @s dismount
tp @a 54 -60 -76 180 2.3
execute as @a run ride @s mount @e[tag=tanque,limit=1]
say ESCENA 65
schedule function escena:e66 11s
