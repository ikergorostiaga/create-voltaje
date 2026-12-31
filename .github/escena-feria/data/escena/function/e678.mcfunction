ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a saturation infinite 0 true
gamemode survival @a
tp @a 7 -60 61 -90 0
execute positioned 7 -60 63.5 run ride @a[limit=1] mount @e[type=voltaje_feria:vagon,limit=1,sort=nearest]
schedule function escena:e678a 2s
