ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
execute as @a at @s run voltaje_planeta parar
weather clear
gamemode spectator @a
tp @a 536 -40 300 facing 482 -52 236
schedule function escena:e620a 12s
