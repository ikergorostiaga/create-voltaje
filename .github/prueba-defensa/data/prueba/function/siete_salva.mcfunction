execute unless entity @e[tag=siete_balandra,nbt={Health:150f}] run say OK la salva del barco de guerra da en la balandra
execute if entity @e[tag=siete_balandra,nbt={Health:150f}] run say FALLO la salva del barco de guerra da en la balandra
data get entity @e[tag=siete_balandra,limit=1] Health
kill @e[tag=siete_barco]
kill @e[tag=siete_balandra]
setblock 1 -60 0 redstone_block
setblock 1 -60 -100 redstone_block
