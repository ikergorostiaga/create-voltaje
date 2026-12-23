scoreboard players set sab prueba 0
execute store result score sab prueba run data get block 0 -60 30 Sabotaje
execute if score sab prueba matches 1.. run say OK el Saboteador apaga la torreta
execute unless score sab prueba matches 1.. run say FALLO el Saboteador apaga la torreta
