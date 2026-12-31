ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
effect clear @a
execute in minecraft:overworld run fill -4 -61 -4 8 -61 8 voltaje_cromo:red_azul
execute in minecraft:overworld run fill -4 -60 7 8 -56 7 voltaje_cromo:cubo_datos
execute in minecraft:overworld run fill -4 -58 7 8 -58 7 voltaje_cromo:luz_red_azul
execute in minecraft:overworld run setblock 2 -60 2 voltaje_cromo:sillon_inmersion[facing=south,parte=pies]{Energia:900000}
execute in minecraft:overworld run setblock 2 -60 3 voltaje_cromo:sillon_inmersion[facing=south,parte=cabecera]
execute in minecraft:overworld run tp @a 2.5 -60 0.2 0 30
give @a diamond 10
item replace entity @a hotbar.4 with diamond_sword
item replace entity @a armor.chest with iron_chestplate
voltaje_cromo ciber datos @a[limit=1] 0
voltaje_cromo ciber nivel @a[limit=1] 0
voltaje_cromo ciber completo 0
schedule function escena:e573a 5s
