execute if data block 140 -60 -298 {EnCurso:1b} run say OK la llamada empieza la oleada
execute unless data block 140 -60 -298 {EnCurso:1b} run say FALLO la llamada empieza la oleada
gamemode spectator @a
tp @a 140 -55 -262 180 -6
say ESCENA 291
schedule function escena:e292 30s
