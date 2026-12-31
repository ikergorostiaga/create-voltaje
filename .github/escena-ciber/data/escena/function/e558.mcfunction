ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
execute in minecraft:overworld run fill -4 -61 -4 8 -61 8 voltaje_cromo:red_azul
execute in minecraft:overworld run fill -4 -60 7 8 -56 7 voltaje_cromo:cubo_datos
execute in minecraft:overworld run fill -4 -58 7 8 -58 7 voltaje_cromo:luz_red_azul
execute in minecraft:overworld run setblock 2 -60 2 voltaje_cromo:sillon_inmersion[facing=south,parte=pies]{Energia:900000}
execute in minecraft:overworld run setblock 2 -60 3 voltaje_cromo:sillon_inmersion[facing=south,parte=cabecera]
execute in minecraft:overworld run tp @a 4.6 -60 -0.6 40 22
execute in minecraft:overworld run time set 18000
schedule function escena:e558a 5s
