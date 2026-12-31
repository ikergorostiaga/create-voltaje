ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode spectator @a
voltaje_espacio venus ir @a[limit=1] ciudad -70 -28 -60
execute as @a at @s run tp @s ~ ~ ~ 45 -6
schedule function escena:e599a 6s
