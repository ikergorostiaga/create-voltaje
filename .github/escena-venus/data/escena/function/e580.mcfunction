ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
voltaje_espacio venus ir @a[limit=1] ciudad 0 0.1 -11
execute as @a at @s run tp @s ~ ~ ~ 0 -4
schedule function escena:e580a 5s
