execute store result score a prueba run voltaje_cromo ciudad estado @a[limit=1]
execute if score a prueba matches 2 run say OK salen los de la otra banda
execute unless score a prueba matches 2 run say FALLO salen los de la otra banda
execute at @a[limit=1] run kill @e[type=voltaje_cromo:pandillero,distance=..60]
schedule function escena:e554c 1s
