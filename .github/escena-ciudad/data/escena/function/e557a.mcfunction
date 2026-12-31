execute store result score a prueba run voltaje_cromo ciudad robar @a[limit=1]
execute if score a prueba matches 1 run say OK se roba un coche del tráfico
execute unless score a prueba matches 1 run say FALLO se roba un coche del tráfico
execute as @a[limit=1] store result score x prueba run data get entity @s Pos[0]
execute as @a[limit=1] store result score z prueba run data get entity @s Pos[2]
say ESCENA 557
schedule function escena:e557b 6s
