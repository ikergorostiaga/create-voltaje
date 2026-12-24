time set 3500
execute as @a run ride @s dismount
gamemode spectator @a
execute at @e[tag=rov,limit=1] run tp @a ~3 ~4 ~4 facing entity @e[tag=rov,limit=1] eyes
say ESCENA 174
schedule function escena:e175 8s
