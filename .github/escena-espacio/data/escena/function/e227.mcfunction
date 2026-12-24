execute at @e[tag=pu,limit=1] run data modify storage escena:x t set from block ~ ~ ~2 {}
tellraw @a {"nbt":"t","storage":"escena:x"}
data modify storage escena:x t set from block 22 -60 30 {}
tellraw @a {"nbt":"t","storage":"escena:x"}
gamemode survival @a
tp @a 24.6 -60 30.5 90 0
say ESCENA 227
schedule function escena:e228 10s
