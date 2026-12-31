ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
execute as @a at @s run voltaje_planeta parar
weather clear
gamemode spectator @a
tp @a 226 -50 246 facing 196 -40 200
schedule function escena:e611a 5s
