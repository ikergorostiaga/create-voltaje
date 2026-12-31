execute as @a[limit=1] store result score x2 prueba run data get entity @s Pos[0]
execute as @a[limit=1] store result score z2 prueba run data get entity @s Pos[2]
scoreboard players operation x prueba -= x2 prueba
scoreboard players operation z prueba -= z2 prueba
scoreboard players operation x prueba *= x prueba
scoreboard players operation z prueba *= z prueba
scoreboard players operation x prueba += z prueba
scoreboard players operation a prueba = x prueba
execute if score a prueba matches 200.. run say OK y se conduce
execute unless score a prueba matches 200.. run say FALLO y se conduce
voltaje_cromo ciudad estado @a[limit=1]
voltaje_cromo ciudad cuenta @a[limit=1]
schedule function escena:fin 2s
