ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a saturation infinite 0 true
gamemode survival @a
kill @e[type=villager]
tp @a -36 -60 -24 0 0
execute positioned -36 -60 -25 run ride @a[limit=1] mount @e[type=voltaje_feria:coche_choque,limit=1,sort=nearest]
schedule function escena:e685a 24s
