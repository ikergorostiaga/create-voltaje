execute store result score a prueba run voltaje_cromo ciber estado @a[limit=1]
execute if score a prueba matches 0 run say OK si lo matan dentro, no muere: vuelve
execute unless score a prueba matches 0 run say FALLO si lo matan dentro, no muere: vuelve
execute store result score a prueba run execute in minecraft:overworld if entity @a[distance=0..,nbt=!{Health:0f}]
execute if score a prueba matches 1 run say OK y está en casa
execute unless score a prueba matches 1 run say FALLO y está en casa
execute store result score a prueba run clear @a diamond 0
execute if score a prueba matches 10.. run say OK con todo lo suyo
execute unless score a prueba matches 10.. run say FALLO con todo lo suyo
schedule function escena:e578 1s
