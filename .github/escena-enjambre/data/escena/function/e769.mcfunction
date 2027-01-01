ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s nuevo
execute as @a run voltaje_enjambre ser @s alien ya
time set 4000
tp @a 41.5 -60 22.5 0 14
execute as @a run voltaje_enjambre habilidad @s todas 9
execute as @a run voltaje_enjambre masa @s 400
setblock 39 -60 26 iron_ore
setblock 38 -60 26 iron_ore
setblock 38 -60 26 gold_ore
schedule function escena:e769a 4s
