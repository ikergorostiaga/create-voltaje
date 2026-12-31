ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
execute as @a at @s run voltaje_planeta parar
weather clear
gamemode spectator @a
tp @a 1 -58 6 facing 1 -59.6 0
schedule function escena:e602a 6s
