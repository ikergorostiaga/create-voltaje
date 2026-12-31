gamemode survival @a
execute in minecraft:overworld run kill @e[type=voltaje_cromo:cuerpo_conectado]
voltaje_cromo ciber datos @a[limit=1] 640
voltaje_cromo ciber nivel @a[limit=1] 2
execute in minecraft:overworld run tp @a 2.5 -60 0.2 0 38
item replace entity @a hotbar.0 with voltaje_cromo:cubierta
schedule function escena:e560a 5s
