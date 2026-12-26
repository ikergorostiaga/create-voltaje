gamemode spectator @a
clear @a
effect clear @a
function escena:llenar
execute at @e[tag=t1] run tp @a ~62 ~44 ~62 facing ~ ~2 ~
say ESCENA 337
schedule function escena:e338 24s
