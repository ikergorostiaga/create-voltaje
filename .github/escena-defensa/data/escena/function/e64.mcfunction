execute as @a run ride @s dismount
tp @a 54 -60 -76 180 -35
execute as @a run ride @s mount @e[tag=tanque,limit=1]
say ESCENA 64
schedule function escena:e65 9s
