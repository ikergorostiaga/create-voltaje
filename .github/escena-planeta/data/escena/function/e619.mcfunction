ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
execute as @a at @s run voltaje_planeta parar
weather clear
gamemode spectator @a
tp @a 446 -30 62 facing 446 -46 42
schedule function escena:e619a 3s
