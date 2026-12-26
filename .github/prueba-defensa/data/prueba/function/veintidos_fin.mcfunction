data get block 500 -60 490
data get block 500 -60 493 Items
data get block 500 -60 515
data get block 515 -60 504
execute if block 498 -60 484 stone_bricks run say OK con más materiales la termina, y pica lo que estorba
execute unless block 498 -60 484 stone_bricks run say FALLO con más materiales la termina, y pica lo que estorba
execute if block 500 -58 484 oak_door[facing=north,half=upper] run say OK la puerta está puesta entera
execute unless block 500 -58 484 oak_door[facing=north,half=upper] run say FALLO la puerta está puesta entera
execute if block 499 -58 486 wall_torch[facing=east] run say OK la antorcha está en su pared
execute unless block 499 -58 486 wall_torch[facing=east] run say FALLO la antorcha está en su pared
execute if block 501 -59 487 chest run say OK el cofre está puesto
execute unless block 501 -59 487 chest run say FALLO el cofre está puesto
execute if data block 501 -59 487 Items[0] run say FALLO el cofre copiado sale vacío
execute unless data block 501 -59 487 Items[0] run say OK el cofre copiado sale vacío
execute if data block 500 -60 493 Items[{id:"minecraft:oak_door",count:2}] run say OK la obra gasta una puerta, no dos
execute unless data block 500 -60 493 Items[{id:"minecraft:oak_door",count:2}] run say FALLO la obra gasta una puerta, no dos
execute if data block 500 -60 490 {Marcha:0b} run say OK la obra se para al acabar
execute unless data block 500 -60 490 {Marcha:0b} run say FALLO la obra se para al acabar
execute if entity @e[type=voltaje:dron_constructor] run say FALLO los drones vuelven a casa
execute unless entity @e[type=voltaje:dron_constructor] run say OK los drones vuelven a casa
execute if block 502 -59 511 oak_door[facing=east,half=lower] run say OK el edificio girado sale girado
execute unless block 502 -59 511 oak_door[facing=east,half=lower] run say FALLO el edificio girado sale girado
execute if block 498 -57 509 stone_bricks run say OK y entero
execute unless block 498 -57 509 stone_bricks run say FALLO y entero
execute if block 514 -60 500 air run say OK la base también desmonta
execute unless block 514 -60 500 air run say FALLO la base también desmonta
execute if block 516 -58 500 air run say OK y desmonta todo
execute unless block 516 -58 500 air run say FALLO y desmonta todo
execute if data block 515 -60 506 Items[{id:"minecraft:bricks",count:9}] run say OK y guarda los bloques en el cofre
execute unless data block 515 -60 506 Items[{id:"minecraft:bricks",count:9}] run say FALLO y guarda los bloques en el cofre
