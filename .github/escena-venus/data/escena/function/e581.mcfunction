ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
voltaje_espacio venus ir @a[limit=1] ciudad 0 0.1 -11
execute in voltaje_espacio:venus at @a run summon voltaje_espacio:colono_venus ^ ^ ^2 {NoAI:1b,Oficio:3,Tags:["foto"],PersistenceRequired:1b}
execute as @a at @s run tp @s ~ ~ ~ facing entity @e[type=voltaje_espacio:colono_venus,tag=foto,limit=1,sort=nearest] eyes
schedule function escena:e581a 4s
