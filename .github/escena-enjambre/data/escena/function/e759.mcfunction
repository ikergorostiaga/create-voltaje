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
execute as @a run voltaje_enjambre materia @s todas 60
execute as @a run voltaje_enjambre habilidad @s densidad 3
execute as @a run voltaje_enjambre habilidad @s garra 2
execute as @a run voltaje_enjambre habilidad @s area 1
execute as @a run voltaje_enjambre habilidad @s filo 1
execute as @a run voltaje_enjambre habilidad @s pinchos 1
execute as @a run voltaje_enjambre habilidad @s agil 1
execute as @a run voltaje_enjambre habilidad @s voracidad 2
execute as @a run voltaje_enjambre habilidad @s vision 1
execute as @a run voltaje_enjambre habilidad @s metabolismo 1
execute as @a run voltaje_enjambre masa @s 180
schedule function escena:e759a 4s
