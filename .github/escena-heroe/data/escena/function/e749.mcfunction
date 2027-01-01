ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
execute as @a run voltaje_heroe traje @s nada
kill @e[tag=bicho]
kill @e[type=voltaje_heroe:centinela]
gamemode survival @a
time set 4000
kill @e[type=voltaje_heroe:meteorito]
kill @e[type=voltaje_heroe:avion]
kill @e[type=voltaje_heroe:villano]
tp @a 50.5 -60 0.5 0 -30
execute as @a run voltaje_heroe traje @s clasico
schedule function escena:e749a 5s
