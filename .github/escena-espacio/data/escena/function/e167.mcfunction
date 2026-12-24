execute at @e[tag=s,limit=1] run tp @a ~-2.4 ~ ~0.5 90 27
function escena:cierra
item replace entity @a armor.head with create:goggles
say ESCENA 167
schedule function escena:e168 8s
