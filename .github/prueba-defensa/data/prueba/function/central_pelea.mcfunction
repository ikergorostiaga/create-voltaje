execute store result score #q prueba run data get entity @e[tag=cgolem,limit=1] Health
execute unless entity @e[tag=cgolem] run scoreboard players set #q prueba 0
execute if score #q prueba matches ..890 run say OK Argos pelea
execute unless score #q prueba matches ..890 run say FALLO Argos pelea
execute store result score #q prueba run data get entity @e[tag=cargos,limit=1] Calor
execute if score #q prueba matches 1.. run say OK y se va calentando
execute unless score #q prueba matches 1.. run say FALLO y se va calentando
kill @e[tag=cgolem]
# la válvula de la pared, con Argos justo delante
execute as @e[tag=cargos] run tp @s 770 -57 793
setblock 763 -57 793 redstone_block
schedule function prueba:central_valvula 1s
