execute store result score a prueba run data get entity @a[limit=1] Health
execute store result score a prueba run voltaje_cromo ciber jefe @a[limit=1]
execute if score a prueba matches 5 run say OK se rompen las anclas
execute unless score a prueba matches 5 run say FALLO se rompen las anclas
schedule function escena:e576b 2s
