# de rodillas no se le rompe la otra con las torretas, pero el pecho está abierto: ahora le hacen más daño
execute store result score antes prueba run data get entity @e[tag=titan,limit=1] Health
damage @e[tag=titan,limit=1] 100 voltaje_defensa:torreta
execute store result score vida prueba run data get entity @e[tag=titan,limit=1] Health
scoreboard players operation antes prueba -= vida prueba
execute if score antes prueba matches 35.. run say OK de rodillas el Titán es más débil
execute unless score antes prueba matches 35.. run say FALLO de rodillas el Titán es más débil
scoreboard players get antes prueba
kill @e[tag=titan]
