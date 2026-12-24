gamemode spectator @a
clear @a
execute at @e[tag=rov,limit=1] run tp @a ~3.6 ~0.3 ~4.4 facing entity @e[tag=rov,limit=1] eyes
say ESCENA 170
schedule function escena:e171 16s
