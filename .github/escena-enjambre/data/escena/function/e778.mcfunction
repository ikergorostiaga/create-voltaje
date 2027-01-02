ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s nuevo
execute as @a run voltaje_enjambre ser @s alien ya
time set 4000
tp @a 0.5 -60 2.5 0 4
execute as @a run voltaje_enjambre habilidad @s densidad 3
execute as @a run voltaje_enjambre habilidad @s filo 2
execute as @a run voltaje_enjambre masa @s 200
schedule function escena:e778a 4s
