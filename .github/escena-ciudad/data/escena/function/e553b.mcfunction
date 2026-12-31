execute store result score a prueba run execute at @a[limit=1] if entity @a[y=46,dy=250,dx=0,dz=0]
execute as @a[limit=1] store result score a prueba run data get entity @s Pos[1]
execute if score a prueba matches 46.. run say OK la placa lo sube al saltar
execute unless score a prueba matches 46.. run say FALLO la placa lo sube al saltar
schedule function escena:e554 1s
