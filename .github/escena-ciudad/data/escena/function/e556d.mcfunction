execute store result score a prueba run voltaje_cromo ciudad estado @a[limit=1]
execute if score a prueba matches 0 run say OK la escolta termina
execute unless score a prueba matches 0 run say FALLO la escolta termina
schedule function escena:e557 1s
