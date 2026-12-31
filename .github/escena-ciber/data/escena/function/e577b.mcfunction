execute store result score a prueba run voltaje_cromo ciber estado @a[limit=1]
execute if score a prueba matches 0 run say OK si golpean su cuerpo, vuelve
execute unless score a prueba matches 0 run say FALLO si golpean su cuerpo, vuelve
execute store result score a prueba run clear @a diamond 0
execute if score a prueba matches 10.. run say OK con sus cosas
execute unless score a prueba matches 10.. run say FALLO con sus cosas
execute store result score a prueba run data get entity @a[limit=1] Health
execute if score a prueba matches 1..17 run say OK y le duele
execute unless score a prueba matches 1..17 run say FALLO y le duele
voltaje_cromo ciber conectar @a[limit=1] 0
schedule function escena:e577c 5s
