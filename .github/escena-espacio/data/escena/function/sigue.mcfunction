execute if entity @e[tag=sigo] as @a at @s run tp @s ~ ~ ~ facing entity @e[tag=sigo,limit=1] eyes
execute if entity @e[tag=sigo] run schedule function escena:sigue 1t
