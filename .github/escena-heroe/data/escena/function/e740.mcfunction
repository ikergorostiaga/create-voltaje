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
execute as @a run voltaje_heroe traje @s clasico
summon husk 53.5 -60 35.5 {Tags:["bicho"]}
summon husk 47.5 -60 35.0 {Tags:["bicho"]}
summon husk 51.5 -60 37.9 {Tags:["bicho"]}
summon husk 49.0 -60 31.5 {Tags:["bicho"]}
schedule function escena:e740a 5s
