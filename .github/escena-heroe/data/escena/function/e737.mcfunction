ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
execute as @a run voltaje_heroe traje @s nada
kill @e[tag=bicho]
kill @e[type=voltaje_heroe:centinela]
gamemode survival @a
time set 4000
tp @a 50.5 -60 -20.5 0 -4
execute as @a run voltaje_heroe traje @s clasico
schedule function escena:e737a 5s
