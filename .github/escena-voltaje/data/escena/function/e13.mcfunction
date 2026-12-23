execute if data block -10 221 9 {Energy:20000} run say FALLO la pista gasta al pasar
execute unless data block -10 221 9 {Energy:20000} run say OK la pista gasta al pasar
execute if entity @a[x=-20,y=210,z=-60,dx=40,dy=30,dz=62] run say OK la pista empuja al jugador
execute unless entity @a[x=-20,y=210,z=-60,dx=40,dy=30,dz=62] run say FALLO la pista empuja al jugador
execute as @a run data get entity @s Pos
say ESCENA 13
schedule function escena:e14 6s
