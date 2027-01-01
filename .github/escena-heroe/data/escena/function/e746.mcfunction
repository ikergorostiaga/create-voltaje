ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
execute as @a run voltaje_heroe traje @s nada
kill @e[tag=bicho]
kill @e[type=voltaje_heroe:centinela]
gamemode survival @a
time set 4000
tp @a 50.5 -60 34.5 0 2
execute as @a run voltaje_heroe traje @s coloso
summon husk 50.8 -60 37.2 {Tags:["bicho"]}
summon villager 46.5 -60 37.2 {Tags:["bicho"]}
summon cow 54.5 -60 37.2 {Tags:["bicho"]}
schedule function escena:e746a 5s
