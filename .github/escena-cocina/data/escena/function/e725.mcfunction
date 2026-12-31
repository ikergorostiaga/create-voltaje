ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
gamemode survival @a
time set 4000
kill @e[tag=bicho]
tp @a 50.5 -60 30.5 0 5
summon cow 52.5 -60 33.5 {Tags:["bicho"]}
summon villager 48.6 -60 32.5 {Tags:["bicho"]}
summon horse 47 -60 36 {Tags:["bicho"]}
schedule function escena:e725a 5s
