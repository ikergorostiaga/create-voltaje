# --- Voltaje 0.22: la campaña y los drones constructores
execute store result score campana prueba run voltaje_campana revisar
execute if score campana prueba matches 100.. run say OK las misiones de la campaña están todas bien
execute unless score campana prueba matches 100.. run say FALLO las misiones de la campaña están todas bien
scoreboard players get campana prueba
# una casa de 5x4x5 con puerta, antorcha, un cofre con cosas dentro y una ventana
fill 484 -60 484 488 -57 488 stone_bricks hollow
setblock 486 -59 484 oak_door[facing=north,half=lower]
setblock 486 -58 484 oak_door[facing=north,half=upper]
setblock 485 -58 486 wall_torch[facing=east]
setblock 487 -59 487 chest[facing=north]{Items:[{Slot:0b,id:"minecraft:diamond",count:5}]}
setblock 484 -58 486 glass
# la base, con energía y un cofre al que le faltan ladrillos
setblock 500 -60 490 voltaje:base_constructora[facing=north]
setblock 501 -60 490 voltaje:bateria_creativa
setblock 500 -60 493 chest{Items:[{Slot:0b,id:"minecraft:stone_bricks",count:60},{Slot:1b,id:"minecraft:oak_door",count:3},{Slot:2b,id:"minecraft:torch",count:8},{Slot:3b,id:"minecraft:chest",count:1},{Slot:4b,id:"minecraft:glass",count:1}]}
execute store result score plano prueba run voltaje_plano 484 -60 484 488 -57 488 500 -60 490
execute if score plano prueba matches 80..90 run say OK el plano copia el edificio entero
execute unless score plano prueba matches 80..90 run say FALLO el plano copia el edificio entero
scoreboard players get plano prueba
# un bloque en medio: con "Quitar lo que estorbe" lo pica
setblock 498 -60 484 gold_block
data merge block 500 -60 490 {Marcha:1b,Limpia:1b}
# otra gratis y girada
setblock 500 -60 515 voltaje:base_constructora[facing=north]
setblock 501 -60 515 voltaje:bateria_creativa
voltaje_plano 484 -60 484 488 -57 488 500 -60 515
data merge block 500 -60 515 {Marcha:1b,Gratis:1b,Sitio:[I;2,0,0,1]}
# y otra que desmonta un muro que ya está
fill 514 -60 500 516 -58 500 bricks
setblock 515 -60 504 voltaje:base_constructora[facing=north]
setblock 516 -60 504 voltaje:bateria_creativa
setblock 515 -60 506 chest
voltaje_plano 514 -60 500 516 -58 500 515 -60 504
data merge block 515 -60 504 {Marcha:1b,Quita:1b,Sitio:[I;4,0,0,0]}
schedule function prueba:veintidos_vuelan 3s
schedule function prueba:veintidos_falta 35s
