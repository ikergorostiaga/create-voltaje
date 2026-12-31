ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
gamemode survival @a
time set 4000
kill @e[tag=bicho]
tp @a 50.5 -60 30.5 0 5
summon chicken 51.6 -60 32 {Tags:["bicho"]}
summon cow 48.5 -60 34 {Tags:["bicho"]}
summon cat 50 -60 33.5 {Tags:["bicho"]}
schedule function escena:e726a 5s
