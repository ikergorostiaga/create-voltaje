ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s nuevo
execute as @a run voltaje_enjambre ser @s alien ya
time set 4000
tp @a 43.5 -60 24.2 20 12
execute as @a run voltaje_enjambre masa @s 60
schedule function escena:e757a 4s
