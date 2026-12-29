execute store result score cr prueba run data get entity @e[tag=e1a,limit=1] Age
execute if score cr prueba matches 15..40 run say OK en cámara lenta el tiempo va cuatro veces más despacio
execute unless score cr prueba matches 15..40 run say FALLO en cámara lenta el tiempo va cuatro veces más despacio
execute store result score cr prueba run data get entity @e[tag=e1b,limit=1] Age
execute if score cr prueba matches 80.. run say OK y lejos, igual que siempre
execute unless score cr prueba matches 80.. run say FALLO y lejos, igual que siempre
execute store result score cr prueba run attribute @e[tag=e2,limit=1] minecraft:generic.attack_damage get 10
execute if score cr prueba matches 60..75 run say OK con la furia pega más del doble
execute unless score cr prueba matches 60..75 run say FALLO con la furia pega más del doble
execute if block 56 -60 5 minecraft:iron_door[open=true] run say OK la puerta hackeada se abre
execute unless block 56 -60 5 minecraft:iron_door[open=true] run say FALLO la puerta hackeada se abre
execute store result score cr prueba run voltaje_cromo torreta 64 -59 5
execute if score cr prueba matches 1 run say OK la torreta hackeada se apaga
execute unless score cr prueba matches 1 run say FALLO la torreta hackeada se apaga
schedule function prueba:cromo_cerebro_fin 5s
