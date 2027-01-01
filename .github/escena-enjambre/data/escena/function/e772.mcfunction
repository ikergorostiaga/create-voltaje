ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s nuevo
execute as @a run voltaje_enjambre ser @s alien ya
time set 12700
tp @a 78.5 -60 22 0 -28
execute as @a run voltaje_enjambre habilidad @s todas 9
execute as @a run voltaje_enjambre habilidad @s conductor 0
execute as @a run voltaje_enjambre masa @s 400
schedule function escena:e772a 4s
