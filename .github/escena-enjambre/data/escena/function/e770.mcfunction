ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s nuevo
execute as @a run voltaje_enjambre ser @s alien ya
time set 4000
setblock 70 -60 28 voltaje_enjambre:nido{Nivel:1,Masa:190f,Energia:190000}
setblock 78 -60 28 voltaje_enjambre:nido{Nivel:2,Masa:300f,Energia:190000}
setblock 87 -60 28 voltaje_enjambre:nido{Nivel:3,Masa:760f,Energia:190000}
tp @a 78.5 -60 18 0 2
execute as @a run voltaje_enjambre habilidad @s todas 9
execute as @a run voltaje_enjambre materia @s todas 90
execute as @a run voltaje_enjambre masa @s 300
item replace entity @a hotbar.0 with air
item replace entity @a hotbar.1 with air
item replace entity @a hotbar.2 with raw_iron
item replace entity @a hotbar.3 with raw_gold
schedule function escena:e770a 4s
