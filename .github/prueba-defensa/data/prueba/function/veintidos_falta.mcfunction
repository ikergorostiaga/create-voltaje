data get block 500 -60 490
execute if block 502 -60 488 stone_bricks run say OK los drones ponen los bloques del plano
execute unless block 502 -60 488 stone_bricks run say FALLO los drones ponen los bloques del plano
execute store result score falta prueba run execute if blocks 484 -60 484 488 -57 488 498 -60 484 all
execute if data block 500 -60 490 {Marcha:1b} run say OK si faltan materiales la obra espera
execute unless data block 500 -60 490 {Marcha:1b} run say FALLO si faltan materiales la obra espera
data modify block 500 -60 493 Items append value {Slot:9b,id:"minecraft:stone_bricks",count:64}
schedule function prueba:veintidos_fin 25s
