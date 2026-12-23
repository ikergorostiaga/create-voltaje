execute if entity @e[tag=tanque,nbt={Pesada:16}] run say FALLO el tanque dispara
execute unless entity @e[tag=tanque,nbt={Pesada:16}] run say OK el tanque dispara
execute as @a run ride @s dismount
kill @e[tag=orb]
setblock 33 -58 -66 barrier
tp @a 33.5 -57 -65.5 180 -8
clear @a
setblock 33 -59 -79 redstone_block
say ESCENA 53
schedule function escena:e54 24s
