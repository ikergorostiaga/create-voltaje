ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s nuevo
execute as @a run voltaje_enjambre ser @s alien ya
time set 4000
tp @a 41.5 -60 23 0 12
execute as @a run voltaje_enjambre habilidad @s todas 9
execute as @a run voltaje_enjambre masa @s 150
schedule function escena:e763a 4s
