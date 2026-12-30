voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
gamemode survival @a
summon horse -44.5 -60 -31.5 {Tame:1b,NoAI:0b,Variant:0,SaddleItem:{id:"minecraft:saddle",count:1},Rotation:[-90f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.3d}]}
tp @a -44.5 -60 -29.9 180 32
say ESCENA 476
schedule function escena:e477 27s
