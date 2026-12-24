execute if entity @a[advancements={voltaje:avioneta=true}] run say OK la avioneta despega de verdad
execute unless entity @a[advancements={voltaje:avioneta=true}] run say FALLO la avioneta despega de verdad
execute as @a run ride @s dismount
gamemode survival @a
clear @a
tp @a 4 -60 5.5 180 20
effect give @a resistance infinite 5 true
item replace entity @a hotbar.0 with voltaje:avioneta_electrica[voltaje:energia=900000]
item replace entity @a hotbar.1 with voltaje:maquina_recreativa
item replace entity @a hotbar.2 with voltaje:coche_electrico
say ESCENA 282
schedule function escena:fin20 14s
