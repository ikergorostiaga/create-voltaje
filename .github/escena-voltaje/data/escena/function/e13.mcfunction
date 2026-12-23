execute if data block -10 221 9 {Energy:20000} run say FALLO la pista gasta al pasar
execute unless data block -10 221 9 {Energy:20000} run say OK la pista gasta al pasar
execute if entity @a[z=-20,dz=22] run say OK la pista empuja al jugador
execute unless entity @a[z=-20,dz=22] run say FALLO la pista empuja al jugador
execute as @a run data get entity @s Pos
say ESCENA 13
schedule function escena:e14 6s
