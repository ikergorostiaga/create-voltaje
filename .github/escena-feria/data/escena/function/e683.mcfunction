ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a saturation infinite 0 true
gamemode survival @a
time set 18000
tp @a 30 -60 -26 0 0
execute positioned 30 -60 -21 run ride @a[limit=1] mount @e[type=voltaje_feria:cabina,limit=1,sort=nearest]
schedule function escena:e683a 3s
