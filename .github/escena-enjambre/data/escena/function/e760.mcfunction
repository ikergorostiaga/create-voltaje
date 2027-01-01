ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s nuevo
execute as @a run voltaje_enjambre ser @s alien ya
time set 4000
tp @a 0.5 -60 12.5 0 6
execute as @a run voltaje_enjambre masa @s 60
execute as @a run voltaje_enjambre materia @s piedra 14
execute as @a run voltaje_enjambre materia @s aleacion 1
schedule function escena:e760a 4s
