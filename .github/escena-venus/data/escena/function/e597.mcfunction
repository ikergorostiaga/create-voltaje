ride @a[limit=1] dismount
execute in voltaje_espacio:venus run kill @e[tag=foto]
ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
item replace entity @a armor.head with voltaje_espacio:casco_espacial
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales
voltaje_espacio venus ir @a[limit=1] ciudad -70 6 60
execute as @a at @s run tp @s ~ ~ ~ 100 0
execute in voltaje_espacio:venus at @a run summon voltaje_espacio:manta_nubes ~ ~-1 ~ {Tags:["foto"],Silla:1b,Tame:1b,PersistenceRequired:1b}
execute in voltaje_espacio:venus at @a run summon voltaje_espacio:manta_nubes ^4 ^2 ^14 {PersistenceRequired:1b,Tags:["foto"]}
execute in voltaje_espacio:venus at @a run summon voltaje_espacio:manta_nubes ^-6 ^4 ^20 {PersistenceRequired:1b,Tags:["foto"]}
schedule function escena:e597m 2t
schedule function escena:e597a 4s
