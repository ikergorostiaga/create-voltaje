execute if data block -10 221 9 {Energy:20000} run say OK la pista parada no gasta
execute unless data block -10 221 9 {Energy:20000} run say FALLO la pista parada no gasta
tp @a -9.5 221.2 12.5 180 30
say ESCENA 12
schedule function escena:e13 4s
