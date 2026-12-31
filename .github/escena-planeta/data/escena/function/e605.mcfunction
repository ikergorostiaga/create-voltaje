ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
execute as @a at @s run voltaje_planeta parar
weather clear
gamemode creative @a
tp @a 2.5 -60 2.6 facing 2.5 -59.6 0.5
schedule function escena:e605a 3s
