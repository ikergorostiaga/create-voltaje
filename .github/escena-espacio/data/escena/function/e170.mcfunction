gamemode spectator @a
clear @a
execute at @e[tag=rov,limit=1] positioned ~3.6 ~ ~4.4 positioned over motion_blocking run tp @a ~ ~0.3 ~ facing entity @e[tag=rov,limit=1] eyes
say ESCENA 170
schedule function escena:e171 16s
