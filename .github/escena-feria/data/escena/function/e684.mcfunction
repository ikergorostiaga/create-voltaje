ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a saturation infinite 0 true
gamemode spectator @a
time set 4000
tp @a -25 -53 -36 facing -35 -60 -22
data merge block -34 -60 -30 {Solo:1b}
summon villager -30 -60 -31
schedule function escena:e684a 6s
